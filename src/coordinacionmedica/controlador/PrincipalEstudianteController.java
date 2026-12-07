package coordinacionmedica.controlador;

import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Usuario;
import coordinacionmedica.servicio.sesion.Sesion;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

/**
 * @author andre
 */
public class PrincipalEstudianteController implements Initializable {

    private Usuario usuario;

    @FXML
    private Label lblNombre;
    @FXML
    private Label lblMatricula;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        usuario = Sesion.obtenerInstancia().obtenerUsuario();
    }

    public void inicializarInformacion(Usuario usuario) {
        this.usuario = usuario;
        mostrarInformacion();
    }

    private void mostrarInformacion() {
        lblNombre.setText(usuario.obtenerPersona().obtenerNombre() + " " +
                usuario.obtenerPersona().obtenerApellidoPaterno());
        Estudiante estudiante = Sesion.obtenerInstancia().obtenerEstudiante();
        if (estudiante != null) {
            lblMatricula.setText(estudiante.obtenerMatricula());
        }
    }

    /* Sección: opciones del estudiante */
    @FXML
    private void abrirRegistrarAsistencia(ActionEvent evento) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("RegistrarAsistenciaView");
            Navegador.mostrarVentana(cargador, "Registrar asistencia", lblNombre);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error",
                    "Error al cargar la ventana de registrar asistencia", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cerrarSesion(ActionEvent evento) {
        Sesion.obtenerInstancia().cerrar();
        try {
            FXMLLoader cargador = Navegador.cargarVista("AutenticacionView");
            Navegador.cambiarPantalla(cargador, "Inicio de sesion", lblNombre);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo cerrar la sesion",
                    Alert.AlertType.ERROR);
        }
    }
}
