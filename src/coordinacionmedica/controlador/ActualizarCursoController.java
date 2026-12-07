package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.CursoDAO;
import coordinacionmedica.servicio.CursoServicio;
import coordinacionmedica.servicio.entidad.Curso;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.stage.Stage;

/**
 * @author Mgg12
 */
public class ActualizarCursoController implements Initializable {

    private static final String ESTILO_CAMPO_ERROR = "-fx-border-color: #c62828;";

    @FXML
    private TextField txtBuscar;
    @FXML
    private Button btnBuscar;
    @FXML
    private Label lblEstadoTabla;
    @FXML
    private TableView<Curso> tblCursos;
    @FXML
    private TableColumn<Curso, String> colNombre;
    @FXML
    private TableColumn<Curso, String> colDescripcion;
    @FXML
    private TableColumn<Curso, String> colHorario;
    @FXML
    private TableColumn<Curso, String> colEstado;
    @FXML
    private TextField txtNombre;
    @FXML
    private Label lblErrorNombre;
    @FXML
    private TextField txtHorario;
    @FXML
    private Label lblErrorHorario;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private Label lblErrorDescripcion;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnGuardar;

    private CursoServicio cursoServicio;
    private ObservableList<Curso> listaCursos;
    private Curso cursoSeleccionado;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        cursoServicio = new CursoServicio(new CursoDAO());
        listaCursos = FXCollections.observableArrayList();
        configurarTabla();
        habilitarFormulario(false);
        cargarCursos("");
    }

    /* Sección: configuración y carga de tabla */
    private void configurarTabla() {
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerNombre()));
        colDescripcion.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerDescripcion()));
        colHorario.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerHorario()));
        colEstado.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerEstaActivo() ? "Activo" : "Inactivo"));

        tblCursos.setPlaceholder(new Label("No se encontraron cursos con ese criterio."));
        tblCursos.setItems(listaCursos);
        tblCursos.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, nuevo) -> llenarCamposCurso(nuevo));
    }

    private void cargarCursos(String filtroNombre) {
        try {
            List<Curso> cursos = (filtroNombre == null || filtroNombre.trim().isEmpty()) ?
                    cursoServicio.obtenerCursos()
                    : cursoServicio.buscarCursosPorNombre(filtroNombre);
            listaCursos.setAll(cursos);
            if (cursos.isEmpty()) {
                lblEstadoTabla.setText("Sin resultados para la busqueda.");
            } else {
                lblEstadoTabla.setText(cursos.size() + " curso(s) encontrado(s).");
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error",
                    "Error al recuperar los cursos de la base de datos.",
                    Alert.AlertType.ERROR);
        }
    }

    private void llenarCamposCurso(Curso curso) {
        cursoSeleccionado = curso;
        limpiarErrores();
        if (curso == null) {
            txtNombre.clear();
            txtHorario.clear();
            txtDescripcion.clear();
            habilitarFormulario(false);
            return;
        }
        habilitarFormulario(true);
        txtNombre.setText(curso.obtenerNombre());
        txtHorario.setText(curso.obtenerHorario());
        txtDescripcion.setText(curso.obtenerDescripcion());
    }

    private void habilitarFormulario(boolean habilitado) {
        txtNombre.setDisable(!habilitado);
        txtHorario.setDisable(!habilitado);
        txtDescripcion.setDisable(!habilitado);
        btnGuardar.setDisable(!habilitado);
    }

    private void limpiarErrores() {
        limpiarErrorCampo(txtNombre, lblErrorNombre);
        limpiarErrorCampo(txtHorario, lblErrorHorario);
        limpiarErrorCampo(txtDescripcion, lblErrorDescripcion);
    }

    private void limpiarErrorCampo(TextInputControl campo, Label etiqueta) {
        campo.setStyle("");
        etiqueta.setText("");
    }

    private void marcarErrorCampo(TextInputControl campo, Label etiqueta, String mensaje) {
        campo.setStyle(ESTILO_CAMPO_ERROR);
        etiqueta.setText(mensaje);
    }

    /* Sección: acciones del formulario */
    @FXML
    private void buscarCursos(ActionEvent evento) {
        cargarCursos(txtBuscar.getText());
    }

    @FXML
    private void guardarCurso(ActionEvent evento) {
        if (cursoSeleccionado == null) {
            Utilidad.generarAlerta("Aviso", "Seleccione un curso de la tabla primero.",
                    Alert.AlertType.WARNING);
            return;
        }

        limpiarErrores();
        String nombreNuevo = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        String horarioNuevo = txtHorario.getText() != null ? txtHorario.getText().trim() : "";
        String descripcionNueva = txtDescripcion.getText() != null ?
                txtDescripcion.getText().trim() : "";

        /* FA01 - Datos incompletos */
        boolean hayFaltantes = false;
        if (nombreNuevo.isEmpty()) {
            marcarErrorCampo(txtNombre, lblErrorNombre, "El nombre es obligatorio.");
            hayFaltantes = true;
        }
        if (horarioNuevo.isEmpty()) {
            marcarErrorCampo(txtHorario, lblErrorHorario, "El horario es obligatorio.");
            hayFaltantes = true;
        }
        if (descripcionNueva.isEmpty()) {
            marcarErrorCampo(txtDescripcion, lblErrorDescripcion,
                    "La descripcion es obligatoria.");
            hayFaltantes = true;
        }
        if (hayFaltantes) {
            Utilidad.generarAlerta("Campos obligatorios",
                    "Todos los campos marcados son obligatorios.", Alert.AlertType.WARNING);
            return;
        }

        /* FA03 - Sin cambios */
        if (nombreNuevo.equals(cursoSeleccionado.obtenerNombre()) &&
                horarioNuevo.equals(cursoSeleccionado.obtenerHorario()) &&
                descripcionNueva.equals(cursoSeleccionado.obtenerDescripcion())) {
            Utilidad.generarAlerta("Sin cambios", "No se realizaron cambios.",
                    Alert.AlertType.INFORMATION);
            return;
        }

        try {
            /* FA02 - Nombre duplicado */
            if (cursoServicio.verificarSiExisteNombreCurso(nombreNuevo,
                    cursoSeleccionado.obtenerIdCurso())) {
                marcarErrorCampo(txtNombre, lblErrorNombre,
                        "Ya existe otro curso con este nombre.");
                Utilidad.generarAlerta("Nombre duplicado",
                        "Ya existe un curso con ese nombre.", Alert.AlertType.WARNING);
                return;
            }

            cursoSeleccionado.establecerNombre(nombreNuevo);
            cursoSeleccionado.establecerHorario(horarioNuevo);
            cursoSeleccionado.establecerDescripcion(descripcionNueva);

            cursoServicio.actualizarCurso(cursoSeleccionado);
            Utilidad.generarAlerta("Exito", "Curso actualizado correctamente.",
                    Alert.AlertType.INFORMATION);
            cerrarVentana();
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "Error en la conexion de la base de datos.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelarOperacion(ActionEvent evento) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
