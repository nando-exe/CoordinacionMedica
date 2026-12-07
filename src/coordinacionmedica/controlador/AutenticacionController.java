package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.PersonalDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.EstudianteServicio;
import coordinacionmedica.servicio.PersonalServicio;
import coordinacionmedica.servicio.UsuarioServicio;
import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Personal;
import coordinacionmedica.servicio.entidad.Usuario;
import coordinacionmedica.servicio.entidad.enumeracion.Rol;
import coordinacionmedica.servicio.sesion.Sesion;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * @author andre
 */
public class AutenticacionController implements Initializable {

    private UsuarioServicio usuarioServicio;

    @FXML
    private Label lblErrorUsuario;
    @FXML
    private Label lblErrorContrasenia;
    @FXML
    private TextField txtUsuario;
    @FXML
    private PasswordField txtContrasenia;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        usuarioServicio = new UsuarioServicio(new UsuarioDAO());
    }

    /* Sección: validación de credenciales e inicio de sesión */
    @FXML
    private void ingresar(ActionEvent evento) {
        if (verificarCamposCompletos()) {
            validarCredenciales(txtUsuario.getText().trim(), txtContrasenia.getText());
        }
    }

    private boolean verificarCamposCompletos() {
        boolean estanCompletos = true;
        lblErrorUsuario.setText("");
        lblErrorContrasenia.setText("");
        if (txtUsuario.getText().trim().isEmpty()) {
            lblErrorUsuario.setText("El nombre de usuario es obligatorio");
            estanCompletos = false;
        }
        if (txtContrasenia.getText().isEmpty()) {
            lblErrorContrasenia.setText("Debes ingresar la contraseña");
            estanCompletos = false;
        }
        return estanCompletos;
    }

    private void validarCredenciales(String nombreUsuario, String contrasenia) {
        try {
            Optional<Usuario> usuarioEncontrado = usuarioServicio.iniciarSesion(nombreUsuario,
                    contrasenia);
            if (!usuarioEncontrado.isPresent()) {
                Utilidad.generarAlerta("Lo sentimos",
                        "El nombre de usuario o contraseña son incorrectos." +
                        "\nVerifica la informacion e intentalo nuevamente",
                        Alert.AlertType.WARNING);
                return;
            }
            Usuario usuario = usuarioEncontrado.get();
            if (!usuario.obtenerEstaActivo()) {
                Utilidad.generarAlerta("Lo sentimos", "Tu cuenta ha sido dada de baja",
                        Alert.AlertType.WARNING);
                return;
            }
            if (!iniciarSesion(usuario)) {
                Utilidad.generarAlerta("Lo sentimos",
                        "No se encontro la informacion asociada a tu cuenta",
                        Alert.AlertType.WARNING);
                return;
            }
            abrirPantallaPrincipal(usuario);
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "Error de inicio de sesion", Alert.AlertType.ERROR);
        }
    }

    private boolean iniciarSesion(Usuario usuario) throws SQLException {
        int idPersona = usuario.obtenerPersona().obtenerIdPersona();
        Estudiante estudiante = null;
        Personal personal = null;
        if (usuario.obtenerRol() == Rol.ESTUDIANTE) {
            EstudianteServicio estudianteServicio = new EstudianteServicio(new EstudianteDAO(),
                    new UsuarioDAO());
            estudiante = estudianteServicio.obtenerEstudiantePorIdPersona(idPersona)
                    .orElse(null);
            if (estudiante == null) {
                return false;
            }
        } else {
            PersonalServicio personalServicio = new PersonalServicio(new PersonalDAO());
            personal = personalServicio.obtenerPorIdPersona(idPersona).orElse(null);
            if (personal == null) {
                return false;
            }
        }
        Sesion.obtenerInstancia().iniciar(usuario, estudiante, personal);
        return true;
    }

    /* Sección: navegación a la pantalla principal según el rol */
    private void abrirPantallaPrincipal(Usuario usuario) {
        try {
            FXMLLoader cargador;
            if (usuario.obtenerRol() == Rol.ESTUDIANTE) {
                cargador = Navegador.cargarVista("PrincipalEstudianteView");
                PrincipalEstudianteController controlador = cargador.getController();
                controlador.inicializarInformacion(usuario);
            } else {
                cargador = Navegador.cargarVista("PrincipalView");
                PrincipalController controlador = cargador.getController();
                controlador.inicializarInformacion(usuario);
            }
            Navegador.cambiarPantalla(cargador, "Coordinacion Medica", txtUsuario);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo abrir la pantalla principal",
                    Alert.AlertType.ERROR);
        }
    }
}
