/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.TutorDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.EstudianteService;
import coordinacionmedica.servicio.TutorService;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Tutor;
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
public class AsignarTutorViewController implements Initializable {
    private Estudiante estudiante;
    @FXML
    private TableView<Tutor> tblTutores;
    @FXML
    private TableColumn colNombre;
    @FXML
    private TableColumn colEspecialidad;
    private ObservableList <Tutor> tutores;
    private TutorService tutorService;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        tutorService = new TutorService(new TutorDAO());
        configurarColumnasTabla();
        cargarTutoresTabla();
    }

    private void configurarColumnasTabla(){
        colNombre.setCellValueFactory(new PropertyValueFactory("nombreCompleto"));
        colEspecialidad.setCellValueFactory(new PropertyValueFactory("especialidad"));
    }

    private void cargarTutoresTabla(){
        try {
            tutores = FXCollections.observableArrayList();
            List <Tutor> tutoresBD = tutorService.obtenerTutores();
            tutores.addAll(tutoresBD);
            tblTutores.setItems(tutores);
        } catch (SQLException ex) {
            Utilidades.generarAlerta("Error", "Error al cargar los tutores", Alert.AlertType.ERROR);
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
        ((Stage) tblTutores.getScene().getWindow()).close();
    }
    private void guardarAsignacion(){
        Tutor tutorSeleccionado = tblTutores.getSelectionModel().getSelectedItem();
        if(tutorSeleccionado == null){
            Utilidades.generarAlerta("Selecciona un tutor",
                    "Debes seleccionar un tutor de la tabla", Alert.AlertType.WARNING);
            return;
        }
        if(estudiante.getTutor() != null){
            if(estudiante.getTutor().getIdTutor() == tutorSeleccionado.getIdTutor()){
                Utilidades.generarAlerta("Tutor ya asignado",
                        "El estudiante ya tiene asignado a ese tutor", Alert.AlertType.WARNING);
                return;
            }
            boolean confirmado = Utilidades.mostrarConfirmacion("Reemplazar tutor",
                    "Este estudiante ya cuenta con un tutor asignado. ¿Desea reemplazarlo?");
            if(!confirmado){
                return;
            }
        }
        try{
            EstudianteService estudianteService = new EstudianteService(new EstudianteDAO(), new UsuarioDAO());
            if(estudianteService.asignarTutor(estudiante.getIdEstudiante(), tutorSeleccionado.getIdTutor())){
                Utilidades.generarAlerta("Asignacion exitosa",
                        "Tutor asignado correctamente", Alert.AlertType.INFORMATION);
                cerrarVentana();
            }else{
                Utilidades.generarAlerta("Error",
                        "No se pudo guardar la asignacion del tutor", Alert.AlertType.ERROR);
            }
        }catch(SQLException ex){
            Utilidades.generarAlerta("Error",
                    "No se pudo guardar la asignacion del tutor", Alert.AlertType.ERROR);
        }
    }
}
