package coordinacionmedica.controlador;

import coordinacionmedica.servicio.entidad.Usuario;
import coordinacionmedica.servicio.entidad.enumeracion.Rol;
import coordinacionmedica.servicio.sesion.Sesion;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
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
        NavegacionSecciones.irConsultarEstudiantes(lblNombre);
    }

    @FXML
    private void abrirRegistrarEstudiante(ActionEvent evento) {
        NavegacionSecciones.abrirVentana("FormularioEstudianteView", "Registrar estudiante",
                lblNombre);
    }

    /* Sección: gestion academica (CU-13 a CU-15, CU-18 y estadisticas) */
    @FXML
    private void abrirRegistrarArea(ActionEvent evento) {
        NavegacionSecciones.abrirVentana("RegistrarAreaView", "Registrar área", lblNombre);
    }

    @FXML
    private void abrirAsignarCalificaciones(ActionEvent evento) {
        NavegacionSecciones.abrirVentana("AsignarCalificacionesView", "Asignar calificaciones",
                lblNombre);
    }

    @FXML
    private void abrirGenerarConstancia(ActionEvent evento) {
        NavegacionSecciones.abrirVentana("GenerarConstanciaView", "Generar constancias",
                lblNombre);
    }

    @FXML
    private void abrirValidarConstancia(ActionEvent evento) {
        NavegacionSecciones.abrirValidarConstancias(lblNombre);
    }

    @FXML
    private void abrirGenerarEstadistica(ActionEvent evento) {
        NavegacionSecciones.abrirVentana("GenerarEstadisticaView", "Generar estadísticas",
                lblNombre);
    }

    /* Sección: gestion de cursos (CU-11 y CU-12) */
    @FXML
    private void abrirActualizarCurso(ActionEvent evento) {
        NavegacionSecciones.abrirVentana("ActualizarCursoView", "Actualizar curso", lblNombre);
    }

    @FXML
    private void abrirAsignarCurso(ActionEvent evento) {
        NavegacionSecciones.abrirVentana("AsignarCursoView", "Asignar curso a estudiantes",
                lblNombre);
    }

    @FXML
    private void abrirEliminarCurso(ActionEvent evento) {
        NavegacionSecciones.abrirVentana("EliminarCursoView", "Dar de baja curso", lblNombre);
    }

    /* Sección: gestion de guardias (CU-16 y CU-17) */
    @FXML
    private void abrirRegistrarGuardia(ActionEvent evento) {
        NavegacionSecciones.abrirVentana("GestionarGuardiaView", "Registrar guardia", lblNombre);
    }

    @FXML
    private void abrirGestionarGuardia(ActionEvent evento) {
        NavegacionSecciones.abrirGestionarGuardias(lblNombre);
    }

    /* Sección: gestion de personal (CU-19 y CU-20) */
    @FXML
    private void abrirRegistrarPersonal(ActionEvent evento) {
        NavegacionSecciones.abrirVentana("GestionarPersonalView", "Registrar personal",
                lblNombre);
    }

    @FXML
    private void abrirGestionarPersonal(ActionEvent evento) {
        NavegacionSecciones.abrirGestionarPersonal(lblNombre);
    }

    /* Sección: cierre de sesión */
    @FXML
    private void cerrarSesion(ActionEvent evento) {
        NavegacionSecciones.cerrarSesion(lblNombre);
    }
}
