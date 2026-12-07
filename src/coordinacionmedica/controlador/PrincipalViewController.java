/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package coordinacionmedica.controlador;

import coordinacionmedica.CoordinacionMedica;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Usuario;
import coordinacionmedica.servicio.pojo.enumeraciones.Rol;
<<<<<<< HEAD
=======
import coordinacionmedica.servicio.sesion.Sesion;
>>>>>>> main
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
<<<<<<< HEAD
import javafx.stage.Modality;
=======
>>>>>>> main
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author andre
 */
public class PrincipalViewController implements Initializable {
    private Usuario usuario;
    @FXML
    private Label lblRol;
    @FXML
    private Label lblNombre;
    @FXML
    private Label respuesta;
    @FXML
    private Label respeuestaaa;
<<<<<<< HEAD
    @FXML
    private Button btnRegistrarGuardia;
    @FXML
    private Button btnGestionarGuardias;
    @FXML
    private Button btnRegistrarPersonal;
    @FXML
    private Button btnGestionarPersonal;
    @FXML
    private Button btnValidarConstancias;
=======
    private Estudiante estudiante;
>>>>>>> main
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
     public void inicializarInformacion(Usuario usuario){
        this.usuario = usuario;
<<<<<<< HEAD
        boolean esCoordinadora = usuario.getRol() == Rol.COORDINADORA;
        btnRegistrarGuardia.setVisible(esCoordinadora);
        btnGestionarGuardias.setVisible(esCoordinadora);
        btnRegistrarPersonal.setVisible(esCoordinadora);
        btnGestionarPersonal.setVisible(esCoordinadora);
        btnValidarConstancias.setVisible(esCoordinadora);
=======
        mostrarInformacion();
    }

    private void mostrarInformacion(){
        lblNombre.setText(usuario.getPersona().getNombre() + " "
                + usuario.getPersona().getApellidoPaterno());
        if(usuario.getRol() == Rol.COORDINADORA){
            lblRol.setText("Coordinadora");
        }else{
            lblRol.setText("Personal");
        }
>>>>>>> main
    }

    @FXML
    private void handleEstudiantes(ActionEvent event) {
    try {
        FXMLLoader loader = new FXMLLoader(
            CoordinacionMedica.class.getResource("vista/EstudiantesView.fxml"));
        Parent vista = loader.load();
        EstudiantesViewController controlador = loader.getController();
        Scene escena = new Scene(vista);
        Stage escenario = (Stage) lblNombre.getScene().getWindow();
        escenario.setScene(escena);
        escenario.setTitle("Estudiante");
        escenario.show();
    } catch (IOException ex) {
        Utilidades.generarAlerta("Error",
            "Error al cargar la ventana de estudiantes",
            Alert.AlertType.ERROR);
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

    @FXML
    private void registrarGuardia(ActionEvent evento) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(
                    "/coordinacionmedica/vista/GestionarGuardiaView.fxml"));
            mostrarVentanaModal(vista, "Registrar guardia");
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    @FXML
    private void gestionarGuardias(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/coordinacionmedica/vista/ListadoGuardiasView.fxml"));
            Parent vista = cargador.load();
            ListadoGuardiasController controlador = cargador.getController();
            if (controlador.verificarSiHayGuardiasParaMostrar()) {
                mostrarVentanaModal(vista, "Gestión de guardias");
            }
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    @FXML
    private void registrarPersonal(ActionEvent evento) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(
                    "/coordinacionmedica/vista/GestionarPersonalView.fxml"));
            mostrarVentanaModal(vista, "Registrar personal");
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    @FXML
    private void gestionarPersonal(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/coordinacionmedica/vista/ListadoPersonalView.fxml"));
            Parent vista = cargador.load();
            ListadoPersonalController controlador = cargador.getController();
            controlador.inicializarSesion(usuario.getNombreUsuario());
            if (controlador.verificarSiHayPersonalParaMostrar()) {
                mostrarVentanaModal(vista, "Gestión de personal");
            }
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    @FXML
    private void validarConstancias(ActionEvent evento) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/coordinacionmedica/vista/ListadoConstanciasView.fxml"));
            Parent vista = cargador.load();
            ListadoConstanciasController controlador = cargador.getController();
            if (controlador.verificarSiHayConstanciasParaMostrar()) {
                mostrarVentanaModal(vista, "Validar constancias");
            }
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    private void mostrarVentanaModal(Parent vista, String titulo) {
        Stage escenario = new Stage();
        escenario.setScene(new Scene(vista));
        escenario.setTitle(titulo);
        escenario.initModality(Modality.APPLICATION_MODAL);
        escenario.showAndWait();
    }

    private void informarErrorAlAbrirPantalla() {
        Utilidades.generarAlerta("Error", "No se pudo abrir la pantalla solicitada.",
                Alert.AlertType.ERROR);
    }
}
