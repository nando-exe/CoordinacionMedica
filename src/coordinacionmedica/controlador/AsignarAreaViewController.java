/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.AreaDAO;
import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.AreaService;
import coordinacionmedica.servicio.EstudianteService;
import coordinacionmedica.servicio.pojo.Area;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.utilidades.Utilidades;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author andre
 */
public class AsignarAreaViewController implements Initializable {
    private Estudiante estudiante;
    @FXML
    private TableView<Area> tblAreas;
    @FXML
    private TableColumn colNombre;
    @FXML
    private TableColumn colDescripcion;
    private ObservableList <Area> areas;
    private AreaService areaService;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        areaService = new AreaService(new AreaDAO());
        configurarColumnasTabla();
        cargarAreasTabla();
    }

    private void configurarColumnasTabla(){
        colNombre.setCellValueFactory(new PropertyValueFactory("nombre"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory("descripcion"));
    }

    private void cargarAreasTabla(){
        try {
            areas = FXCollections.observableArrayList();
            List <Area> areasBD = areaService.obtenerAreas();
            areas.addAll(areasBD);
            tblAreas.setItems(areas);
        } catch (SQLException ex) {
            Utilidades.generarAlerta("Error", "Error al cargar la ventana de las areas", Alert.AlertType.ERROR);
        }
    }

    public void inicializarInformacion(Estudiante estudiante){
        this.estudiante = estudiante;
    }

    @FXML
    private void handleBtnGuardar(ActionEvent event) {
        guardarAsignacion();
    }

    @FXML
    private void handleBtnCancelar(ActionEvent event) {
        cerrarVentana();
    }

    private void cerrarVentana(){
        ((Stage) tblAreas.getScene().getWindow()).close();
    }
    private void guardarAsignacion(){
        Area areaSeleccionada = tblAreas.getSelectionModel().getSelectedItem();
        if(areaSeleccionada == null){
            Utilidades.generarAlerta("Selecciona un area",
                    "Por favor, selecciona un area de la tabla", Alert.AlertType.WARNING);
            return;
        }
        if(estudiante.getArea() != null){
            if(estudiante.getArea().getIdArea() == areaSeleccionada.getIdArea()){
                Utilidades.generarAlerta("Area ya asignada",
                        "El estudiante ya tiene asignada esa area", Alert.AlertType.WARNING);
                return;
            }
            boolean confirmado = Utilidades.mostrarConfirmacion("Reemplazar area",
                    "Este estudiante ya cuenta con un area asignada. ¿Deseas reemplazarla?");
            if(!confirmado){
                return;
            }
        }
        try{
            EstudianteService estudianteService = new EstudianteService(new EstudianteDAO(), new UsuarioDAO());
            if(estudianteService.asignarArea(estudiante.getIdEstudiante(), areaSeleccionada.getIdArea())){
                Utilidades.generarAlerta("Asignacion exitosa",
                        "Area asignada correctamente", Alert.AlertType.INFORMATION);
                cerrarVentana();
            }else{
                Utilidades.generarAlerta("Error",
                        "No se pudo guardar la asignacion del area", Alert.AlertType.ERROR);
            }
        }catch(SQLException ex){
            Utilidades.generarAlerta("Error",
                    "No se pudo guardar la asignacion del area", Alert.AlertType.ERROR);
        }
    }
}
