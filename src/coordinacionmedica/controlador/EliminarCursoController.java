package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.CursoDAO;
import coordinacionmedica.servicio.CursoServicio;
import coordinacionmedica.servicio.entidad.Curso;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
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
import javafx.stage.Stage;

/**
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

    private CursoServicio cursoServicio;
    private ObservableList<Curso> listaCursos;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        cursoServicio = new CursoServicio(new CursoDAO());
        listaCursos = FXCollections.observableArrayList();
        configurarTabla();
        cargarCursosActivos();
    }

    /* Sección: configuración y carga de cursos activos */
    private void configurarTabla() {
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerNombre()));
        colDescripcion.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerDescripcion()));
        colHorario.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerHorario()));

        tblCursosActivos.setPlaceholder(new Label("No existen cursos activos disponibles."));
        tblCursosActivos.setItems(listaCursos);
        tblCursosActivos.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, nuevo) -> actualizarDetalleInscritos(nuevo));
    }

    private void cargarCursosActivos() {
        try {
            List<Curso> cursos = cursoServicio.obtenerCursosActivos();
            listaCursos.setAll(cursos);
            btnDarDeBaja.setDisable(cursos.isEmpty());
            if (cursos.isEmpty()) {
                lblDetalleInscritos.setText("No hay cursos activos para dar de baja.");
            } else {
                lblDetalleInscritos.setText("Seleccione un curso para ver sus inscritos.");
            }
        } catch (SQLException excepcion) {
            btnDarDeBaja.setDisable(true);
            Utilidad.generarAlerta("Error", "Error al cargar los cursos activos.",
                    Alert.AlertType.ERROR);
        }
    }

    private void actualizarDetalleInscritos(Curso curso) {
        if (curso == null) {
            lblDetalleInscritos.setText("Seleccione un curso para ver sus inscritos.");
            return;
        }
        try {
            int inscritos = cursoServicio.contarEstudiantesInscritos(curso.obtenerIdCurso());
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
            Utilidad.generarAlerta("Aviso", "Seleccione un curso activo para darlo de baja.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            int inscritos = cursoServicio.contarEstudiantesInscritos(curso.obtenerIdCurso());
            String mensaje = "¿Esta seguro de dar de baja el curso \"" + curso.obtenerNombre() +
                    "\"?";
            /* FA01 - Curso con estudiantes inscritos en proceso */
            if (inscritos > 0) {
                mensaje += "\n\nAdvertencia: hay " + inscritos +
                        " estudiante(s) inscritos en proceso. Conservaran su historial, " +
                        "pero el curso dejara de estar disponible para nuevas asignaciones.";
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

            cursoServicio.darDeBajaCurso(curso.obtenerIdCurso());
            Utilidad.generarAlerta("Baja exitosa",
                    "El curso paso a estado inactivo correctamente.",
                    Alert.AlertType.INFORMATION);
            cerrarVentana(evento);
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "Error en la conexion de la base de datos.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cerrarVentana(ActionEvent evento) {
        Stage escenario = (Stage) btnCerrar.getScene().getWindow();
        escenario.close();
    }
}
