package coordinacionmedica.controlador;

import coordinacionmedica.servicio.entidad.Usuario;
import coordinacionmedica.servicio.sesion.Sesion;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;

/**
 * Abre las secciones del sistema. La usan el menu principal y el menu lateral para que
 * las dos formas de navegar abran las mismas pantallas.
 *
 * @author andre
 */
public final class NavegacionSecciones {

    private NavegacionSecciones() {
    }

    /* Sección: pantallas que se muestran en la ventana principal */
    public static void irPrincipal(Node origen) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("PrincipalView");
            PrincipalController controlador = cargador.getController();
            controlador.inicializarInformacion(Sesion.obtenerInstancia().obtenerUsuario());
            Navegador.cambiarPantalla(cargador, "Coordinación Médica", origen);
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    public static void irConsultarEstudiantes(Node origen) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("ConsultarEstudianteView");
            Navegador.cambiarPantalla(cargador, "Consultar estudiantes", origen);
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    public static void cerrarSesion(Node origen) {
        Sesion.obtenerInstancia().cerrar();
        try {
            FXMLLoader cargador = Navegador.cargarVista("AutenticacionView");
            Navegador.cambiarPantalla(cargador, "Inicio de sesion", origen);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo cerrar la sesion",
                    Alert.AlertType.ERROR);
        }
    }

    /* Sección: pantallas que se abren en una ventana aparte */
    public static void abrirVentana(String nombreVista, String titulo, Node origen) {
        try {
            FXMLLoader cargador = Navegador.cargarVista(nombreVista);
            Navegador.mostrarVentana(cargador, titulo, origen);
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    public static void abrirValidarConstancias(Node origen) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("ListadoConstanciasView");
            ListadoConstanciasController controlador = cargador.getController();
            if (controlador.verificarSiHayConstanciasParaMostrar()) {
                Navegador.mostrarVentana(cargador, "Validar constancias", origen);
            }
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    public static void abrirGestionarGuardias(Node origen) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("ListadoGuardiasView");
            ListadoGuardiasController controlador = cargador.getController();
            if (controlador.verificarSiHayGuardiasParaMostrar()) {
                Navegador.mostrarVentana(cargador, "Gestionar guardias", origen);
            }
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    public static void abrirGestionarPersonal(Node origen) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("ListadoPersonalView");
            ListadoPersonalController controlador = cargador.getController();
            Usuario usuario = Sesion.obtenerInstancia().obtenerUsuario();
            controlador.inicializarSesion(usuario.obtenerNombreUsuario());
            if (controlador.verificarSiHayPersonalParaMostrar()) {
                Navegador.mostrarVentana(cargador, "Gestionar personal", origen);
            }
        } catch (IOException excepcion) {
            informarErrorAlAbrirPantalla();
        }
    }

    private static void informarErrorAlAbrirPantalla() {
        Utilidad.generarAlerta("Error", "No se pudo abrir la pantalla solicitada.",
                Alert.AlertType.ERROR);
    }
}
