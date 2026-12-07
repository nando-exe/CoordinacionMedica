/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package coordinacionmedica.controlador;

import coordinacionmedica.CoordinacionMedica;
import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.PersonalDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.EstudianteService;
import coordinacionmedica.servicio.PersonalService;
import coordinacionmedica.servicio.UsuarioService;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Personal;
import coordinacionmedica.servicio.pojo.Usuario;
import coordinacionmedica.servicio.pojo.enumeraciones.Rol;
import coordinacionmedica.servicio.sesion.Sesion;
import coordinacionmedica.utilidades.Utilidades;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author andre
 */
public class AutenticacionViewController implements Initializable {
    
    @FXML
    private Label lblErrorUsuario;
    @FXML
    private Label lblErrorContrasenia;
    @FXML
    private TextField tftUsuario;
    @FXML
    private PasswordField tftContrasenia;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void handleBtnIngresar(ActionEvent event) {
        String nombreUsuario  = tftUsuario.getText();
        String contrasenia = tftContrasenia.getText();
        if(sonCamposVacios()){
            validarCredenciales(nombreUsuario, contrasenia);
        }
    }
    
    private void validarCredenciales(String nombreUsuario, String contrasenia){
        UsuarioService usuarioService = new UsuarioService(new UsuarioDAO());
        try{
            Optional<Usuario> usuarioEncontrado =
                    usuarioService.iniciarSesion(nombreUsuario, contrasenia);
            if(!usuarioEncontrado.isPresent()){
                Utilidades.generarAlerta("Lo sentimos",
                        "El nombre de usuario o contraseña son incorrectos."
                        + "\nVerifica la informacion e intentalo nuevamente",
                        Alert.AlertType.WARNING);
                return;
            }
            Usuario usuario = usuarioEncontrado.get();
            if(!usuario.isEstaActivo()){
                Utilidades.generarAlerta("Lo sentimos",
                        "Tu cuenta ha sido dada de baja", Alert.AlertType.WARNING);
                return;
            }
            if(!iniciarSesion(usuario)){
                Utilidades.generarAlerta("Lo sentimos",
                        "No se encontro la informacion asociada a tu cuenta",
                        Alert.AlertType.WARNING);
                return;
            }
            Utilidades.generarAlerta("Credenciales correctas",
                    "Hola, " + usuario.getNombreUsuario()
                    + " bienvenido al Sistema de la Coordinacion Medica",
                    Alert.AlertType.INFORMATION);
            irPantallaPrincipal(usuario);
        }catch (SQLException ex){
            Utilidades.generarAlerta("Error",
                    "Error de inicio de sesion", Alert.AlertType.ERROR);
        }
    }
    
    private boolean iniciarSesion(Usuario usuario) throws SQLException {
        int idPersona = usuario.getPersona().getIdPersona();
        Estudiante estudiante = null;
        Personal personal = null;
        if(usuario.getRol() == Rol.ESTUDIANTE){
            EstudianteService estudianteService = new EstudianteService(new EstudianteDAO(), new UsuarioDAO());
            estudiante = estudianteService.obtenerEstudiantePorIdPersona(idPersona).orElse(null);
            if(estudiante == null){
                return false;
            }
        } else {
            PersonalService personalService = new PersonalService(new PersonalDAO());
            personal = personalService.obtenerPorIdPersona(idPersona).orElse(null);
            if(personal == null){
                return false;
            }
        }
        Sesion.getInstancia().iniciar(usuario, estudiante, personal);
        return true;
    }

    private boolean sonCamposVacios(){
        boolean esValido = true;
        lblErrorUsuario.setText("");
        lblErrorContrasenia.setText("");
        if(tftUsuario.getText().isEmpty()){
            lblErrorUsuario.setText ("El nombre de usuario es obligatorio");
            esValido = false;
        }
        if(tftContrasenia.getText().isEmpty()){
            lblErrorContrasenia.setText("Debes ingresar la contraseña");
            esValido = false;
        }
        return esValido;
    }
    private void irPantallaPrincipal(Usuario usuario ){
        try{
            Stage escenario = (Stage) tftUsuario.getScene().getWindow();
            Parent vista;
            if(usuario.getRol() == Rol.ESTUDIANTE){
                FXMLLoader loader = new FXMLLoader(CoordinacionMedica.class.getResource("vista/PrincipalEstudianteView.fxml"));
                vista = loader.load();
                PrincipalEstudianteViewController controlador = loader.getController();
                controlador.inicializarInformacion(usuario);
            }else{
                FXMLLoader loader = new FXMLLoader(CoordinacionMedica.class.getResource("vista/PrincipalView.fxml"));
                vista = loader.load();
                PrincipalViewController controlador = loader.getController();
                controlador.inicializarInformacion(usuario);
            }
            Scene escena = new Scene(vista);
            escenario.setScene(escena);
            escenario.setTitle("Coordinacion Medica");
            escenario.show();
        } catch(IOException ex){
            ex.printStackTrace();
        }
    }
}
