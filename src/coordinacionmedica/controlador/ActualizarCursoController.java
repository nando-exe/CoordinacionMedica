package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.CursoDAO;
import coordinacionmedica.servicio.CursoService;
import coordinacionmedica.servicio.pojo.Curso;
import coordinacionmedica.utilidades.Utilidades;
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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

/**
 * Controlador para actualizar datos de un curso existente (CU-11).
 *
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

    private CursoService cursoService;
    private ObservableList<Curso> listaCursos;
    private Curso cursoSeleccionado;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        cursoService = new CursoService(new CursoDAO());
        listaCursos = FXCollections.observableArrayList();
        configurarTabla();
        habilitarFormulario(false);
        cargarCursos("");
    }

    /* Sección: configuración y carga de tabla */
    private void configurarTabla() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colHorario.setCellValueFactory(new PropertyValueFactory<>("horario"));
        colEstado.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().isEstaActivo() ? "Activo" : "Inactivo"));

        tblCursos.setPlaceholder(new Label("No se encontraron cursos con ese criterio."));
        tblCursos.setItems(listaCursos);
        tblCursos.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, nuevo) -> llenarCamposCurso(nuevo));
    }

    private void cargarCursos(String filtroNombre) {
        try {
            List<Curso> cursos = (filtroNombre == null || filtroNombre.trim().isEmpty())
                    ? cursoService.obtenerCursos()
                    : cursoService.buscarCursosPorNombre(filtroNombre);
            listaCursos.setAll(cursos);
            if (cursos.isEmpty()) {
                lblEstadoTabla.setText("Sin resultados para la busqueda.");
            } else {
                lblEstadoTabla.setText(cursos.size() + " curso(s) encontrado(s).");
            }
        } catch (SQLException excepcion) {
            Utilidades.generarAlerta("Error",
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
        txtNombre.setText(curso.getNombre());
        txtHorario.setText(curso.getHorario());
        txtDescripcion.setText(curso.getDescripcion());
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
            Utilidades.generarAlerta("Aviso", "Seleccione un curso de la tabla primero.",
                    Alert.AlertType.WARNING);
            return;
        }

        limpiarErrores();
        String nombreNuevo = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        String horarioNuevo = txtHorario.getText() != null ? txtHorario.getText().trim() : "";
        String descripcionNueva = txtDescripcion.getText() != null
                ? txtDescripcion.getText().trim() : "";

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
            Utilidades.generarAlerta("Campos obligatorios",
                    "Todos los campos marcados son obligatorios.", Alert.AlertType.WARNING);
            return;
        }

        /* FA03 - Sin cambios */
        if (nombreNuevo.equals(cursoSeleccionado.getNombre())
                && horarioNuevo.equals(cursoSeleccionado.getHorario())
                && descripcionNueva.equals(cursoSeleccionado.getDescripcion())) {
            Utilidades.generarAlerta("Sin cambios", "No se realizaron cambios.",
                    Alert.AlertType.INFORMATION);
            return;
        }

        try {
            /* FA02 - Nombre duplicado */
            if (cursoService.existeNombreCurso(nombreNuevo, cursoSeleccionado.getIdCurso())) {
                marcarErrorCampo(txtNombre, lblErrorNombre,
                        "Ya existe otro curso con este nombre.");
                Utilidades.generarAlerta("Nombre duplicado",
                        "Ya existe un curso con ese nombre.", Alert.AlertType.WARNING);
                return;
            }

            cursoSeleccionado.setNombre(nombreNuevo);
            cursoSeleccionado.setHorario(horarioNuevo);
            cursoSeleccionado.setDescripcion(descripcionNueva);

            cursoService.actualizarCurso(cursoSeleccionado);
            Utilidades.generarAlerta("Exito", "Curso actualizado correctamente.",
                    Alert.AlertType.INFORMATION);
            cargarCursos(txtBuscar.getText());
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
