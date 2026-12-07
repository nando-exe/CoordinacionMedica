package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.TutorDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.EstudianteServicio;
import coordinacionmedica.servicio.TutorServicio;
import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Tutor;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * @author andre
 */
public class AsignarTutorController implements Initializable {

    private Estudiante estudiante;
    private TutorServicio tutorServicio;
    private EstudianteServicio estudianteServicio;

    @FXML
    private TableView<Tutor> tblTutores;
    @FXML
    private TableColumn<Tutor, String> colNombre;
    @FXML
    private TableColumn<Tutor, String> colEspecialidad;

    /* Sección: inicialización y carga de tutores */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        tutorServicio = new TutorServicio(new TutorDAO());
        estudianteServicio = new EstudianteServicio(new EstudianteDAO(), new UsuarioDAO());
        configurarColumnas();
    }

    public void inicializarInformacion(Estudiante estudiante) {
        this.estudiante = estudiante;
        cargarTutores();
    }

    private void configurarColumnas() {
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerNombreCompleto()));
        colEspecialidad.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerEspecialidad()));
    }

    private void cargarTutores() {
        try {
            List<Tutor> tutores = tutorServicio.obtenerTutores();
            tblTutores.setItems(FXCollections.observableArrayList(tutores));
            if (tutores.isEmpty()) {
                Utilidad.generarAlerta("Sin tutores",
                        "No hay tutores disponibles, registra uno antes de asignarlo",
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "Error al cargar los tutores",
                    Alert.AlertType.ERROR);
        }
    }

    /* Sección: guardado de la asignación del tutor */
    @FXML
    private void guardarAsignacion(ActionEvent evento) {
        Tutor tutorSeleccionado = tblTutores.getSelectionModel().getSelectedItem();
        if (tutorSeleccionado == null) {
            Utilidad.generarAlerta("Selecciona un tutor",
                    "Debes seleccionar un tutor de la tabla", Alert.AlertType.WARNING);
            return;
        }
        if (estudiante.obtenerTutor() != null) {
            if (estudiante.obtenerTutor().obtenerIdTutor() == tutorSeleccionado.obtenerIdTutor()) {
                Utilidad.generarAlerta("Tutor ya asignado",
                        "El estudiante ya tiene asignado a ese tutor", Alert.AlertType.WARNING);
                return;
            }
            /* FA03: el estudiante ya tiene tutor */
            boolean confirmado = Utilidad.mostrarConfirmacion("Reemplazar tutor",
                    "Este estudiante ya cuenta con un tutor asignado. ¿Desea reemplazarlo?");
            if (!confirmado) {
                return;
            }
        }
        try {
            boolean seAsigno = estudianteServicio.asignarTutor(estudiante.obtenerIdEstudiante(),
                    tutorSeleccionado.obtenerIdTutor());
            if (seAsigno) {
                Utilidad.generarAlerta("Asignación exitosa", "Tutor asignado correctamente",
                        Alert.AlertType.INFORMATION);
                Navegador.cerrarVentana(tblTutores);
            } else {
                informarErrorAlGuardar();
            }
        } catch (SQLException excepcion) {
            informarErrorAlGuardar();
        }
    }

    private void informarErrorAlGuardar() {
        Utilidad.generarAlerta("Error", "No se pudo guardar la asignación del tutor",
                Alert.AlertType.ERROR);
    }

    @FXML
    private void cancelarAsignacion(ActionEvent evento) {
        Navegador.cerrarVentana(tblTutores);
    }
}
