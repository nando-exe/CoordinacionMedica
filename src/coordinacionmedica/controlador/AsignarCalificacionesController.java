package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.CalificacionDAO;
import coordinacionmedica.modelo.dao.CursoDAO;
import coordinacionmedica.servicio.CalificacionServicio;
import coordinacionmedica.servicio.CursoServicio;
import coordinacionmedica.servicio.entidad.Calificacion;
import coordinacionmedica.servicio.entidad.Curso;
import coordinacionmedica.servicio.sesion.Sesion;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleObjectProperty;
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
import javafx.stage.Stage;

/**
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

    private CursoServicio cursoServicio;
    private CalificacionServicio calificacionServicio;
    private ObservableList<Calificacion> listaCalificaciones;
    private Calificacion filaSeleccionada;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        cursoServicio = new CursoServicio(new CursoDAO());
        calificacionServicio = new CalificacionServicio(new CalificacionDAO());
        listaCalificaciones = FXCollections.observableArrayList();

        configurarTabla();
        cargarAniosResidencia();
        cargarCursosActivos();
    }

    /* Sección: configuración de tabla y filtros */
    private void configurarTabla() {
        colMatricula.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerMatricula()));
        colEstudiante.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerNombreEstudiante()));
        colAnio.setCellValueFactory(celda -> new SimpleObjectProperty<>(
                celda.getValue().obtenerAnioResidencia()));
        colCalificacion.setCellValueFactory(celda -> {
                    Double valor = celda.getValue().obtenerValor();
                    return new SimpleStringProperty(
                    valor != null ? String.valueOf(valor) : "Sin calificar");
                });
        colFecha.setCellValueFactory(celda -> {
                    String fecha = celda.getValue().obtenerFechaRegistro();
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
            List<Curso> cursos = cursoServicio.obtenerCursosActivos();
            cmbCurso.setItems(FXCollections.observableArrayList(cursos));
            if (!cursos.isEmpty()) {
                cmbCurso.getSelectionModel().selectFirst();
                cargarListaEstudiantes();
            } else {
                btnCargar.setDisable(true);
                btnGuardar.setDisable(true);
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudieron cargar los cursos.",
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
        String etiquetaModo = (calificacion.obtenerValor() != null) ?
                " (Editando calificacion)" : " (Nueva)";
        lblEstudianteSeleccionado.setText(calificacion.obtenerNombreEstudiante() + etiquetaModo);
        txtCalificacion.setText(calificacion.obtenerValor() != null ?
                String.valueOf(calificacion.obtenerValor()) : "");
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
            List<Calificacion> registros = calificacionServicio.obtenerCalificacionesPorCurso(
                    curso.obtenerIdCurso(), anio);
            listaCalificaciones.setAll(registros);
            btnGuardar.setDisable(registros.isEmpty());
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "Error al cargar los estudiantes inscritos.",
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
            Utilidad.generarAlerta("Aviso", "Seleccione un estudiante de la tabla.",
                    Alert.AlertType.WARNING);
            return;
        }
        limpiarErrorCalificacion();
        String textoValor = txtCalificacion.getText() != null ?
                txtCalificacion.getText().trim() : "";
        /* FA01 - Calificación inválida */
        if (textoValor.isEmpty()) {
            marcarErrorCalificacion("Ingrese una calificacion numerica entre 0 y 10.");
            return;
        }
        try {
            double valor = Double.parseDouble(textoValor);
            if (!calificacionServicio.verificarSiCalificacionEsValida(valor)) {
                marcarErrorCalificacion("La calificacion debe estar entre 0 y 10.");
                return;
            }
            filaSeleccionada.establecerValor(valor);
            filaSeleccionada.establecerFechaRegistro(LocalDate.now().toString());
            tblCalificaciones.refresh();
        } catch (NumberFormatException excepcion) {
            marcarErrorCalificacion("La calificacion debe ser un valor numerico valido.");
        }
    }

    @FXML
    private void guardarCalificaciones(ActionEvent evento) {
        List<Calificacion> porGuardar = new ArrayList<>();
        int idResponsable = Sesion.obtenerInstancia().verificarSiHaySesionActiva() ?
                Sesion.obtenerInstancia().obtenerUsuario().obtenerIdUsuario() : 1;
        String fechaHoy = LocalDate.now().toString();

        for (Calificacion calificacion : listaCalificaciones) {
            Double valor = calificacion.obtenerValor();
            if (valor != null) {
                if (!calificacionServicio.verificarSiCalificacionEsValida(valor)) {
                    Utilidad.generarAlerta("Calificacion invalida",
                            "Todas las calificaciones deben estar entre 0 y 10.",
                            Alert.AlertType.WARNING);
                    return;
                }
                calificacion.establecerFechaRegistro(fechaHoy);
                calificacion.establecerIdResponsable(idResponsable);
                porGuardar.add(calificacion);
            }
        }

        if (porGuardar.isEmpty()) {
            Utilidad.generarAlerta("Aviso",
                    "Capture al menos una calificacion antes de guardar.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            calificacionServicio.guardarCalificaciones(porGuardar);
            Utilidad.generarAlerta("Exito",
                    "Calificaciones guardadas correctamente.", Alert.AlertType.INFORMATION);
            cargarListaEstudiantes();
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "Error en la conexion de la base de datos.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelarOperacion(ActionEvent evento) {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
