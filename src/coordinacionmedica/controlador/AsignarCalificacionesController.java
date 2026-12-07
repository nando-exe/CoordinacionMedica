package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.CalificacionDAO;
import coordinacionmedica.modelo.dao.CursoDAO;
import coordinacionmedica.servicio.CalificacionService;
import coordinacionmedica.servicio.CursoService;
import coordinacionmedica.servicio.pojo.Calificacion;
import coordinacionmedica.servicio.pojo.Curso;
import coordinacionmedica.servicio.sesion.Sesion;
import coordinacionmedica.utilidades.Utilidades;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

/**
 * Controlador para asignar o modificar calificaciones de estudiantes por curso y anio (CU-14).
 *
 * @author Mgg12
 */
public class AsignarCalificacionesController implements Initializable {

    private static final String ESTILO_CAMPO_ERROR = "-fx-border-color: #c62828;";

    @FXML
    private ComboBox<Curso> cmbCurso;
    @FXML
    private ComboBox<String> cmbAnioResidencia;
    @FXML
    private Button btnCargar;
    @FXML
    private TableView<Calificacion> tblCalificaciones;
    @FXML
    private TableColumn<Calificacion, String> colMatricula;
    @FXML
    private TableColumn<Calificacion, String> colEstudiante;
    @FXML
    private TableColumn<Calificacion, Integer> colAnio;
    @FXML
    private TableColumn<Calificacion, String> colCalificacion;
    @FXML
    private TableColumn<Calificacion, String> colFecha;
    @FXML
    private Label lblEstudianteSeleccionado;
    @FXML
    private TextField txtCalificacion;
    @FXML
    private Button btnAsignarValor;
    @FXML
    private Label lblErrorCalificacion;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnGuardar;

    private CursoService cursoService;
    private CalificacionService calificacionService;
    private ObservableList<Calificacion> listaCalificaciones;
    private Calificacion filaSeleccionada;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        cursoService = new CursoService(new CursoDAO());
        calificacionService = new CalificacionService(new CalificacionDAO());
        listaCalificaciones = FXCollections.observableArrayList();

        configurarTabla();
        cargarAniosResidencia();
        cargarCursosActivos();
    }

    /* Sección: configuración de tabla y filtros */
    private void configurarTabla() {
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colEstudiante.setCellValueFactory(new PropertyValueFactory<>("nombreEstudiante"));
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anioResidencia"));
        colCalificacion.setCellValueFactory(celda -> {
            Double valor = celda.getValue().getValor();
            return new SimpleStringProperty(
                    valor != null ? String.valueOf(valor) : "Sin calificar");
        });
        colFecha.setCellValueFactory(celda -> {
            String fecha = celda.getValue().getFechaRegistro();
            return new SimpleStringProperty(fecha != null ? fecha : "-");
        });

        tblCalificaciones.setPlaceholder(new Label(
                "No hay estudiantes inscritos para el curso y anio seleccionados."));
        tblCalificaciones.setItems(listaCalificaciones);
        tblCalificaciones.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, nuevo) -> mostrarEstudianteSeleccionado(nuevo));
    }

    private void cargarAniosResidencia() {
        cmbAnioResidencia.setItems(FXCollections.observableArrayList(
                "Todos", "1", "2", "3", "4"));
        cmbAnioResidencia.getSelectionModel().selectFirst();
    }

    private void cargarCursosActivos() {
        try {
            List<Curso> cursos = cursoService.obtenerCursosActivos();
            cmbCurso.setItems(FXCollections.observableArrayList(cursos));
            if (!cursos.isEmpty()) {
                cmbCurso.getSelectionModel().selectFirst();
                cargarListaEstudiantes();
            } else {
                btnCargar.setDisable(true);
                btnGuardar.setDisable(true);
            }
        } catch (SQLException excepcion) {
            Utilidades.generarAlerta("Error", "No se pudieron cargar los cursos.",
                    Alert.AlertType.ERROR);
        }
    }

    private void mostrarEstudianteSeleccionado(Calificacion calificacion) {
        filaSeleccionada = calificacion;
        limpiarErrorCalificacion();
        if (calificacion == null) {
            lblEstudianteSeleccionado.setText("Ninguno");
            txtCalificacion.clear();
            return;
        }
        String etiquetaModo = (calificacion.getValor() != null)
                ? " (Editando calificacion)" : " (Nueva)";
        lblEstudianteSeleccionado.setText(calificacion.getNombreEstudiante() + etiquetaModo);
        txtCalificacion.setText(calificacion.getValor() != null
                ? String.valueOf(calificacion.getValor()) : "");
    }

    private void limpiarErrorCalificacion() {
        txtCalificacion.setStyle("");
        lblErrorCalificacion.setText("");
    }

    private void marcarErrorCalificacion(String mensaje) {
        txtCalificacion.setStyle(ESTILO_CAMPO_ERROR);
        lblErrorCalificacion.setText(mensaje);
    }

    @FXML
    private void cargarEstudiantes(ActionEvent evento) {
        cargarListaEstudiantes();
    }

    private void cargarListaEstudiantes() {
        Curso curso = cmbCurso.getValue();
        if (curso == null) {
            return;
        }
        int anio = obtenerAnioSeleccionado();
        try {
            List<Calificacion> registros = calificacionService.obtenerCalificacionesPorCurso(
                    curso.getIdCurso(), anio);
            listaCalificaciones.setAll(registros);
            btnGuardar.setDisable(registros.isEmpty());
        } catch (SQLException excepcion) {
            Utilidades.generarAlerta("Error", "Error al cargar los estudiantes inscritos.",
                    Alert.AlertType.ERROR);
        }
    }

    private int obtenerAnioSeleccionado() {
        String seleccion = cmbAnioResidencia.getValue();
        if (seleccion == null || "Todos".equals(seleccion)) {
            return 0;
        }
        return Integer.parseInt(seleccion);
    }

    /* Sección: validación y guardado de calificaciones */
    @FXML
    private void aplicarCalificacion(ActionEvent evento) {
        if (filaSeleccionada == null) {
            Utilidades.generarAlerta("Aviso", "Seleccione un estudiante de la tabla.",
                    Alert.AlertType.WARNING);
            return;
        }
        limpiarErrorCalificacion();
        String textoValor = txtCalificacion.getText() != null
                ? txtCalificacion.getText().trim() : "";
        /* FA01 - Calificación inválida */
        if (textoValor.isEmpty()) {
            marcarErrorCalificacion("Ingrese una calificacion numerica entre 0 y 10.");
            return;
        }
        try {
            double valor = Double.parseDouble(textoValor);
            if (!calificacionService.esCalificacionValida(valor)) {
                marcarErrorCalificacion("La calificacion debe estar entre 0 y 10.");
                return;
            }
            filaSeleccionada.setValor(valor);
            filaSeleccionada.setFechaRegistro(LocalDate.now().toString());
            tblCalificaciones.refresh();
        } catch (NumberFormatException excepcion) {
            marcarErrorCalificacion("La calificacion debe ser un valor numerico valido.");
        }
    }

    @FXML
    private void guardarCalificaciones(ActionEvent evento) {
        List<Calificacion> porGuardar = new ArrayList<>();
        int idResponsable = Sesion.getInstancia().haySesionActiva()
                ? Sesion.getInstancia().getUsuario().getIdUsuario() : 1;
        String fechaHoy = LocalDate.now().toString();

        for (Calificacion calificacion : listaCalificaciones) {
            if (calificacion.getValor() != null) {
                if (!calificacionService.esCalificacionValida(calificacion.getValor())) {
                    Utilidades.generarAlerta("Calificacion invalida",
                            "Todas las calificaciones deben estar entre 0 y 10.",
                            Alert.AlertType.WARNING);
                    return;
                }
                calificacion.setFechaRegistro(fechaHoy);
                calificacion.setIdResponsable(idResponsable);
                porGuardar.add(calificacion);
            }
        }

        if (porGuardar.isEmpty()) {
            Utilidades.generarAlerta("Aviso",
                    "Capture al menos una calificacion antes de guardar.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            calificacionService.guardarCalificaciones(porGuardar);
            Utilidades.generarAlerta("Exito",
                    "Calificaciones guardadas correctamente.", Alert.AlertType.INFORMATION);
            cargarListaEstudiantes();
        } catch (SQLException excepcion) {
            Utilidades.generarAlerta("Error", "Error en la conexion de la base de datos.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelarOperacion(ActionEvent evento) {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
