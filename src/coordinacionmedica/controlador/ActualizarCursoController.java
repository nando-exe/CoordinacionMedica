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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

/**
 * Controlador para actualizar datos de un curso existente (CU-11).
 *
 * @author Mgg12
 */
public class ActualizarCursoController implements Initializable {

    @FXML
    private TextField txtBuscar;
    @FXML
    private Button btnBuscar;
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
    private TextField txtHorario;
    @FXML
    private TextArea txtDescripcion;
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
        cargarCursos("");
    }

    /* Sección: configuración y carga de tabla */
    private void configurarTabla() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colHorario.setCellValueFactory(new PropertyValueFactory<>("horario"));
        colEstado.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().isEstaActivo() ? "Activo" : "Inactivo"));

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
        } catch (SQLException excepcion) {
            Utilidades.generarAlerta("Error",
                    "Error al recuperar los cursos de la base de datos.",
                    Alert.AlertType.ERROR);
        }
    }

    private void llenarCamposCurso(Curso curso) {
        cursoSeleccionado = curso;
        if (curso == null) {
            txtNombre.clear();
            txtHorario.clear();
            txtDescripcion.clear();
            return;
        }
        txtNombre.setText(curso.getNombre());
        txtHorario.setText(curso.getHorario());
        txtDescripcion.setText(curso.getDescripcion());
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

        String nombreNuevo = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        String horarioNuevo = txtHorario.getText() != null ? txtHorario.getText().trim() : "";
        String descripcionNueva = txtDescripcion.getText() != null
                ? txtDescripcion.getText().trim() : "";

        /* FA01 - Datos incompletos */
        if (nombreNuevo.isEmpty() || horarioNuevo.isEmpty() || descripcionNueva.isEmpty()) {
            Utilidades.generarAlerta("Campos obligatorios",
                    "Todos los campos son obligatorios.", Alert.AlertType.WARNING);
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
