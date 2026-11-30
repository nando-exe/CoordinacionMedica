/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package coordinacionmedica.controlador;

import coordinacionmedica.servicio.pojo.Usuario;
import coordinacionmedica.servicio.pojo.enumeraciones.Rol;
import coordinacionmedica.utilidades.Utilidades;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author andre
 */
public class PrincipalViewController implements Initializable {
    private Usuario usuario;
    @FXML
    private Label lblMatricula;
    @FXML
    private Label lblNombre;
    @FXML
    private Label respuesta;
    @FXML
    private Label respeuestaaa;
    @FXML
    private Button btnRegistrarGuardia;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
     public void inicializarInformacion(Usuario usuario){
        this.usuario = usuario;
        btnRegistrarGuardia.setVisible(usuario.getRol() == Rol.COORDINADORA);
    }

    @FXML
    private void handleEstudiantes(ActionEvent event) {
    }

    @FXML
    private void registrarGuardia(ActionEvent evento) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(
                    "/coordinacionmedica/vista/GestionarGuardiaView.fxml"));
            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.setTitle("Registrar guardia");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
        } catch (IOException excepcion) {
            Utilidades.generarAlerta("Error", "No se pudo abrir la pantalla de guardias.",
                    Alert.AlertType.ERROR);
        }
    }
}