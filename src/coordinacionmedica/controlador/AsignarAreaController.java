package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.AreaDAO;
import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.AreaServicio;
import coordinacionmedica.servicio.EstudianteServicio;
import coordinacionmedica.servicio.entidad.Area;
import coordinacionmedica.servicio.entidad.Estudiante;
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
public class AsignarAreaController implements Initializable {

    private Estudiante estudiante;
    private AreaServicio areaServicio;
    private EstudianteServicio estudianteServicio;

    @FXML
    private TableView<Area> tblAreas;
    @FXML
    private TableColumn<Area, String> colNombre;
    @FXML
    private TableColumn<Area, String> colDescripcion;

    /* Sección: inicialización y carga de áreas */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        areaServicio = new AreaServicio(new AreaDAO());
        estudianteServicio = new EstudianteServicio(new EstudianteDAO(), new UsuarioDAO());
        configurarColumnas();
    }

    public void inicializarInformacion(Estudiante estudiante) {
        this.estudiante = estudiante;
        cargarAreas();
    }

    private void configurarColumnas() {
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerNombre()));
        colDescripcion.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerDescripcion()));
    }

    private void cargarAreas() {
        try {
            List<Area> areas = areaServicio.obtenerAreas();
            tblAreas.setItems(FXCollections.observableArrayList(areas));
            if (areas.isEmpty()) {
                Utilidad.generarAlerta("Sin áreas",
                        "No hay áreas disponibles, registra una antes de asignarla",
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "Error al cargar las áreas", Alert.AlertType.ERROR);
        }
    }

    /* Sección: guardado de la asignación del área */
    @FXML
    private void guardarAsignacion(ActionEvent evento) {
        Area areaSeleccionada = tblAreas.getSelectionModel().getSelectedItem();
        if (areaSeleccionada == null) {
            Utilidad.generarAlerta("Selecciona un área",
                    "Por favor, selecciona un área de la tabla", Alert.AlertType.WARNING);
            return;
        }
        if (estudiante.obtenerArea() != null) {
            if (estudiante.obtenerArea().obtenerIdArea() == areaSeleccionada.obtenerIdArea()) {
                Utilidad.generarAlerta("Área ya asignada",
                        "El estudiante ya tiene asignada esa área", Alert.AlertType.WARNING);
                return;
            }
            /* FA03: el estudiante ya tiene area */
            boolean confirmado = Utilidad.mostrarConfirmacion("Reemplazar área",
                    "Este estudiante ya cuenta con un área asignada. ¿Deseas reemplazarla?");
            if (!confirmado) {
                return;
            }
        }
        try {
            boolean seAsigno = estudianteServicio.asignarArea(estudiante.obtenerIdEstudiante(),
                    areaSeleccionada.obtenerIdArea());
            if (seAsigno) {
                Utilidad.generarAlerta("Asignación exitosa", "Área asignada correctamente",
                        Alert.AlertType.INFORMATION);
                Navegador.cerrarVentana(tblAreas);
            } else {
                informarErrorAlGuardar();
            }
        } catch (SQLException excepcion) {
            informarErrorAlGuardar();
        }
    }

    private void informarErrorAlGuardar() {
        Utilidad.generarAlerta("Error", "No se pudo guardar la asignación del área",
                Alert.AlertType.ERROR);
    }

    @FXML
    private void cancelarAsignacion(ActionEvent evento) {
        Navegador.cerrarVentana(tblAreas);
    }
}
