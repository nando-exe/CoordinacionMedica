/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package coordinacionmedica.controlador;

import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Tutor;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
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

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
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
        
    }
}
