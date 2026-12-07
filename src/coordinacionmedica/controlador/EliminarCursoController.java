package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.CursoDAO;
import coordinacionmedica.servicio.CursoService;
import coordinacionmedica.servicio.pojo.Curso;
import coordinacionmedica.utilidades.Utilidades;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

/**
 * Controlador para dar de baja logica un curso activo (CU-13).
 *
 * @author Mgg12
 */
public class EliminarCursoController implements Initializable {

    @FXML
    private TableView<Curso> tblCursosActivos;
    @FXML
    private TableColumn<Curso, String> colNombre;
    @FXML
    private TableColumn<Curso, String> colDescripcion;
    @FXML
    private TableColumn<Curso, String> colHorario;
    @FXML
    private Label lblDetalleInscritos;
    @FXML
    private Button btnCerrar;
    @FXML
    private Button btnDarDeBaja;

    private CursoService cursoService;
    private ObservableList<Curso> listaCursos;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        cursoService = new CursoService(new CursoDAO());
        listaCursos = FXCollections.observableArrayList();
        configurarTabla();
        cargarCursosActivos();
    }

    /* Sección: configuración y carga de cursos activos */
    private void configurarTabla() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colHorario.setCellValueFactory(new PropertyValueFactory<>("horario"));

        tblCursosActivos.setPlaceholder(new Label("No existen cursos activos disponibles."));
        tblCursosActivos.setItems(listaCursos);
        tblCursosActivos.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, nuevo) -> actualizarDetalleInscritos(nuevo));
    }

    private void cargarCursosActivos() {
        try {
            List<Curso> cursos = cursoService.obtenerCursosActivos();
            listaCursos.setAll(cursos);
            btnDarDeBaja.setDisable(cursos.isEmpty());
            if (cursos.isEmpty()) {
                lblDetalleInscritos.setText("No hay cursos activos para dar de baja.");
            } else {
                lblDetalleInscritos.setText("Seleccione un curso para ver sus inscritos.");
            }
        } catch (SQLException excepcion) {
            btnDarDeBaja.setDisable(true);
            Utilidades.generarAlerta("Error", "Error al cargar los cursos activos.",
                    Alert.AlertType.ERROR);
        }
    }

    private void actualizarDetalleInscritos(Curso curso) {
        if (curso == null) {
            lblDetalleInscritos.setText("Seleccione un curso para ver sus inscritos.");
            return;
        }
        try {
            int inscritos = cursoService.contarEstudiantesInscritos(curso.getIdCurso());
            lblDetalleInscritos.setText("Estudiantes inscritos en proceso: " + inscritos);
        } catch (SQLException excepcion) {
            lblDetalleInscritos.setText("No se pudo consultar el total de inscritos.");
        }
    }

    /* Sección: confirmación y baja lógica del curso */
    @FXML
    private void darDeBajaCurso(ActionEvent evento) {
        Curso curso = tblCursosActivos.getSelectionModel().getSelectedItem();
        if (curso == null) {
            Utilidades.generarAlerta("Aviso", "Seleccione un curso activo para darlo de baja.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            int inscritos = cursoService.contarEstudiantesInscritos(curso.getIdCurso());
            String mensaje = "¿Esta seguro de dar de baja el curso \"" + curso.getNombre() + "\"?";
            /* FA01 - Curso con estudiantes inscritos en proceso */
            if (inscritos > 0) {
                mensaje += "\n\nAdvertencia: hay " + inscritos
                        + " estudiante(s) inscritos en proceso. Conservaran su historial, "
                        + "pero el curso dejara de estar disponible para nuevas asignaciones.";
            }

            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar baja de curso");
            confirmacion.setHeaderText(null);
            confirmacion.setContentText(mensaje);

            Optional<ButtonType> respuesta = confirmacion.showAndWait();
            /* FA02 - Cancelar baja */
            if (!respuesta.isPresent() || respuesta.get() != ButtonType.OK) {
                lblDetalleInscritos.setText("Baja cancelada, no se realizaron cambios.");
                return;
            }

            cursoService.darDeBajaCurso(curso.getIdCurso());
            Utilidades.generarAlerta("Baja exitosa",
                    "El curso paso a estado inactivo correctamente.",
                    Alert.AlertType.INFORMATION);
            cargarCursosActivos();
        } catch (SQLException excepcion) {
            Utilidades.generarAlerta("Error", "Error en la conexion de la base de datos.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cerrarVentana(ActionEvent evento) {
        Stage escenario = (Stage) btnCerrar.getScene().getWindow();
        escenario.close();
    }
}
