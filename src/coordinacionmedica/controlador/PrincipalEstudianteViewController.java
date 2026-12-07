/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package coordinacionmedica.controlador;

import coordinacionmedica.CoordinacionMedica;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Usuario;
import coordinacionmedica.servicio.sesion.Sesion;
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
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author andre
 */
public class PrincipalEstudianteViewController implements Initializable {
    private Usuario usuario;
    @FXML
    private Label lblNombre;
    @FXML
    private Label lblMatricula;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    public void inicializarInformacion(Usuario usuario){
        this.usuario = usuario;
        mostrarInformacion();
    }

    private void mostrarInformacion(){
        lblNombre.setText(usuario.getPersona().getNombre() + " "
                + usuario.getPersona().getApellidoPaterno());
        Estudiante estudiante = Sesion.getInstancia().getEstudiante();
        if(estudiante != null){
            lblMatricula.setText(estudiante.getMatricula());
        }
    }

    @FXML
    private void handleBtnRegistrarAsistencia(ActionEvent event) {
        try{
            Parent vista = FXMLLoader.load(
                CoordinacionMedica.class.getResource("vista/RegistrarAsistenciaView.fxml"));
            Scene escena = new Scene(vista);
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Registrar asistencia");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
        }catch(IOException ex){
            Utilidades.generarAlerta("Error",
                "Error al cargar la ventana de registrar asistencia", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleBtnCerrarSesion(ActionEvent event) {
        try{
            Sesion.getInstancia().cerrar();
            Parent vista = FXMLLoader.load(
                CoordinacionMedica.class.getResource("vista/AutenticacionView.fxml"));
            Scene escena = new Scene(vista);
            Stage escenario = (Stage) lblNombre.getScene().getWindow();
            escenario.setScene(escena);
            escenario.setTitle("Inicio de sesion");
            escenario.show();
        }catch(IOException ex){
            Utilidades.generarAlerta("Error",
                "No se pudo cerrar la sesion", Alert.AlertType.ERROR);
        }
    }
}
