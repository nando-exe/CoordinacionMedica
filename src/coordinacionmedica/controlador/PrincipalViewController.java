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
    @FXML
    private Button btnGestionarGuardias;
    @FXML
    private Button btnRegistrarPersonal;
    @FXML
    private Button btnGestionarPersonal;
    @FXML
    private Button btnValidarConstancias;
    @FXML
    private Button btnActualizarCurso;
    @FXML
    private Button btnAsignarCurso;
    @FXML
    private Button btnEliminarCurso;
    @FXML
    private Button btnAsignarCalificaciones;
    @FXML
    private Button btnEstadisticas;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
     public void inicializarInformacion(Usuario usuario){
        this.usuario = usuario;
        boolean esCoordinadora = usuario.getRol() == Rol.COORDINADORA;
        boolean esPersonalOCoordinadora = esCoordinadora || usuario.getRol() == Rol.PERSONAL;
        btnRegistrarGuardia.setVisible(esCoordinadora);
        btnGestionarGuardias.setVisible(esCoordinadora);
        btnRegistrarPersonal.setVisible(esCoordinadora);
        btnGestionarPersonal.setVisible(esCoordinadora);
        btnValidarConstancias.setVisible(esCoordinadora);
        btnActualizarCurso.setVisible(esPersonalOCoordinadora);
        btnAsignarCurso.setVisible(esPersonalOCoordinadora);
        btnEliminarCurso.setVisible(esPersonalOCoordinadora);
        btnAsignarCalificaciones.setVisible(esCoordinadora);
        btnEstadisticas.setVisible(esCoordinadora);
    }

    @FXML
    private void handleEstudiantes(ActionEvent event) {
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

    @FXML
    private void abrirActualizarCurso(ActionEvent evento) {
        abrirVistaModal("/coordinacionmedica/vista/ActualizarCursoView.fxml",
                "Actualizar datos de curso");
    }

    @FXML
    private void abrirAsignarCurso(ActionEvent evento) {
        abrirVistaModal("/coordinacionmedica/vista/AsignarCursoView.fxml",
                "Asignar curso a estudiante");
    }

    @FXML
    private void abrirEliminarCurso(ActionEvent evento) {
        abrirVistaModal("/coordinacionmedica/vista/EliminarCursoView.fxml",
                "Eliminar / Dar de baja curso");
    }

    @FXML
    private void abrirAsignarCalificaciones(ActionEvent evento) {
        abrirVistaModal("/coordinacionmedica/vista/AsignarCalificacionesView.fxml",
                "Asignar calificaciones");
    }

    @FXML
    private void abrirEstadisticas(ActionEvent evento) {
        abrirVistaModal("/coordinacionmedica/vista/EstadisticasView.fxml",
                "Generar estadisticas");
    }

    private void abrirVistaModal(String rutaFxml, String titulo) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(rutaFxml));
            mostrarVentanaModal(vista, titulo);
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
