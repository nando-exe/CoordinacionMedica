/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package coordinacionmedica.controlador;

import coordinacionmedica.servicio.interfaz.IObservadorEstudiante;
import coordinacionmedica.servicio.pojo.Estudiante;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author andre
 */
public class FormularioEstudianteViewController implements Initializable {
    private IObservadorEstudiante observador;


    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    public void recibirInformacion(IObservadorEstudiante observador){
        this.observador = observador;
    }

    @FXML
    private void handlleBtnGuardarRegistro(ActionEvent event) {
        
    }
    // manda la notificacion al observador para que se actualice
    private void notificarRegistro(Estudiante estudianteRegistrado){
        if(observador != null){
            observador.obtenerResultadosEstudiante(estudianteRegistrado);
        }
    }

    private void cerrarVentana(ActionEvent event){
        Stage escenario = (Stage) ((Node) event.getSource()).getScene().getWindow();
        escenario.close();
    }

    @FXML
    private void handleBtnCerrar(ActionEvent event) {
        cerrarVentana(event);
    }

}
