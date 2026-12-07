package coordinacionmedica.controlador;

import coordinacionmedica.servicio.entidad.Usuario;
import coordinacionmedica.servicio.entidad.enumeracion.Rol;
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
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

/**
 * @author andre
 */
public class PrincipalController implements Initializable {

    private Usuario usuario;

    @FXML
    private Label lblNombre;
    @FXML
    private Label lblRol;
    @FXML
    private Button btnAsignarCalificaciones;
    @FXML
    private Button btnGenerarConstancia;
    @FXML
    private Button btnValidarConstancia;
    @FXML
    private Button btnGenerarEstadistica;
    @FXML
    private Pane pnlGuardias;
    @FXML
    private Pane pnlPersonal;

    /* Sección: inicialización y opciones según el rol */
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
        boolean esCoordinadora = usuario.obtenerRol() == Rol.COORDINADORA;
        lblRol.setText(esCoordinadora ? "Coordinadora" : "Personal");
        /* CU-13 lo pueden usar el personal administrativo y la Coordinadora; las demas
           opciones academicas, las guardias y el personal son solo de la Coordinadora */
        mostrarElemento(btnAsignarCalificaciones, esCoordinadora);
        mostrarElemento(btnGenerarConstancia, esCoordinadora);
        mostrarElemento(btnValidarConstancia, esCoordinadora);
        mostrarElemento(btnGenerarEstadistica, esCoordinadora);
        mostrarElemento(pnlGuardias, esCoordinadora);
        mostrarElemento(pnlPersonal, esCoordinadora);
    }

    private void mostrarElemento(Node elemento, boolean esVisible) {
        elemento.setVisible(esVisible);
        elemento.setManaged(esVisible);
    }

    /* Sección: gestion de estudiantes (CU-01 a CU-08) */
    @FXML
    private void abrirConsultarEstudiante(ActionEvent evento) {
        abrirVentana("ConsultarEstudianteView", "Consultar estudiantes");
    }

    @FXML
    private void abrirRegistrarEstudiante(ActionEvent evento) {
        abrirVentana("FormularioEstudianteView", "Registrar estudiante");
    }

    /* Sección: gestion academica (CU-13 a CU-15, CU-18 y estadisticas) */
    @FXML
    private void abrirRegistrarArea(ActionEvent evento) {
        abrirVentana("RegistrarAreaView", "Registrar área");
    }

    @FXML
    private void abrirAsignarCalificaciones(ActionEvent evento) {
        abrirVentana("AsignarCalificacionesView", "Asignar calificaciones");
    }

    @FXML
    private void abrirGenerarConstancia(ActionEvent evento) {
        abrirVentana("GenerarConstanciaView", "Generar constancias");
    }

    @FXML
    private void abrirValidarConstancia(ActionEvent evento) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("ListadoConstanciasView");
            ListadoConstanciasController controlador = cargador.getController();
            if (controlador.verificarSiHayConstanciasParaMostrar()) {
                Navegador.mostrarVentana(cargador, "Validar constancias", lblNombre);
            }
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    @FXML
    private void abrirGenerarEstadistica(ActionEvent evento) {
        abrirVentana("GenerarEstadisticaView", "Generar estadísticas");
    }

    /* Sección: gestion de cursos (CU-11 y CU-12) */
    @FXML
    private void abrirActualizarCurso(ActionEvent evento) {
        abrirVentana("ActualizarCursoView", "Actualizar curso");
    }

    @FXML
    private void abrirAsignarCurso(ActionEvent evento) {
        abrirVentana("AsignarCursoView", "Asignar curso a estudiantes");
    }

    @FXML
    private void abrirEliminarCurso(ActionEvent evento) {
        abrirVentana("EliminarCursoView", "Dar de baja curso");
    }

    /* Sección: gestion de guardias (CU-16 y CU-17) */
    @FXML
    private void abrirRegistrarGuardia(ActionEvent evento) {
        abrirVentana("GestionarGuardiaView", "Registrar guardia");
    }

    @FXML
    private void abrirGestionarGuardia(ActionEvent evento) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("ListadoGuardiasView");
            ListadoGuardiasController controlador = cargador.getController();
            if (controlador.verificarSiHayGuardiasParaMostrar()) {
                Navegador.mostrarVentana(cargador, "Gestionar guardias", lblNombre);
            }
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    /* Sección: gestion de personal (CU-19 y CU-20) */
    @FXML
    private void abrirRegistrarPersonal(ActionEvent evento) {
        abrirVentana("GestionarPersonalView", "Registrar personal");
    }

    @FXML
    private void abrirGestionarPersonal(ActionEvent evento) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("ListadoPersonalView");
            ListadoPersonalController controlador = cargador.getController();
            controlador.inicializarSesion(usuario.obtenerNombreUsuario());
            if (controlador.verificarSiHayPersonalParaMostrar()) {
                Navegador.mostrarVentana(cargador, "Gestionar personal", lblNombre);
            }
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    /* Sección: cierre de sesión y apertura de ventanas */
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

    private void abrirVentana(String nombreVista, String titulo) {
        try {
            FXMLLoader cargador = Navegador.cargarVista(nombreVista);
            Navegador.mostrarVentana(cargador, titulo, lblNombre);
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    private void informarErrorAlAbrirPantalla() {
        Utilidad.generarAlerta("Error", "No se pudo abrir la pantalla solicitada.",
                Alert.AlertType.ERROR);
    }
}
