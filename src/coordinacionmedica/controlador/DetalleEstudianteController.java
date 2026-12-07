package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.EstudianteServicio;
import coordinacionmedica.servicio.UsuarioServicio;
import coordinacionmedica.servicio.entidad.Estudiante;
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
import javafx.scene.control.TextField;

/**
 * @author andre
 */
public class DetalleEstudianteController implements Initializable {

    private static final String SIN_ASIGNAR = "Sin asignar";

    private Estudiante estudiante;
    private EstudianteServicio estudianteServicio;
    private UsuarioServicio usuarioServicio;

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidoPaterno;
    @FXML
    private TextField txtApellidoMaterno;
    @FXML
    private TextField txtMatricula;
    @FXML
    private TextField txtFechaNacimiento;
    @FXML
    private TextField txtSexo;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtNombreUsuario;
    @FXML
    private TextField txtTutor;
    @FXML
    private TextField txtArea;

    /* Sección: inicialización y datos del estudiante */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        estudianteServicio = new EstudianteServicio(new EstudianteDAO(), new UsuarioDAO());
        usuarioServicio = new UsuarioServicio(new UsuarioDAO());
    }

    public void inicializarInformacion(Estudiante estudiante) {
        this.estudiante = estudiante;
        // Se consulta la BD para no mostrar una copia desactualizada del estudiante
        recargarEstudiante();
    }

    private void recargarEstudiante() {
        try {
            Optional<Estudiante> estudianteActualizado = estudianteServicio.obtenerEstudiante(
                    estudiante.obtenerIdEstudiante());
            if (estudianteActualizado.isPresent()) {
                estudiante = estudianteActualizado.get();
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "Error al recuperar datos del estudiante",
                    Alert.AlertType.ERROR);
        }
        mostrarInformacion();
    }

    private void mostrarInformacion() {
        txtNombre.setText(estudiante.obtenerNombre());
        txtApellidoPaterno.setText(estudiante.obtenerApellidoPaterno());
        txtApellidoMaterno.setText(estudiante.obtenerApellidoMaterno());
        txtMatricula.setText(estudiante.obtenerMatricula());
        txtFechaNacimiento.setText(estudiante.obtenerFechaNacimiento().toString());
        txtSexo.setText(estudiante.obtenerSexo());
        txtTelefono.setText(estudiante.obtenerTelefono());
        if (estudiante.obtenerTutor() != null) {
            txtTutor.setText(estudiante.obtenerTutor().obtenerNombre() + " " +
                    estudiante.obtenerTutor().obtenerApellidoPaterno());
        } else {
            txtTutor.setText(SIN_ASIGNAR);
        }
        if (estudiante.obtenerArea() != null) {
            txtArea.setText(estudiante.obtenerArea().obtenerNombre());
        } else {
            txtArea.setText(SIN_ASIGNAR);
        }
        mostrarNombreUsuario();
    }

    private void mostrarNombreUsuario() {
        try {
            String nombreUsuario = usuarioServicio.obtenerNombreUsuario(
                    estudiante.obtenerPersona().obtenerIdUsuario()).orElse("");
            txtNombreUsuario.setText(nombreUsuario);
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo obtener el nombre de usuario",
                    Alert.AlertType.ERROR);
        }
    }

    /* Sección: navegación a las opciones del estudiante */
    @FXML
    private void abrirAsignarTutor(ActionEvent evento) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("AsignarTutorView");
            AsignarTutorController controlador = cargador.getController();
            controlador.inicializarInformacion(estudiante);
            Navegador.mostrarVentana(cargador, "Asignar tutor", txtNombre);
            recargarEstudiante();
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "Error al cargar la ventana de asignar tutor",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void abrirAsignarArea(ActionEvent evento) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("AsignarAreaView");
            AsignarAreaController controlador = cargador.getController();
            controlador.inicializarInformacion(estudiante);
            Navegador.mostrarVentana(cargador, "Asignar área", txtNombre);
            recargarEstudiante();
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "Error al cargar la ventana de asignar area",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void abrirAsistenciaExtemporanea(ActionEvent evento) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("AsistenciaExtemporaneaView");
            AsistenciaExtemporaneaController controlador = cargador.getController();
            controlador.inicializarInformacion(estudiante);
            Navegador.mostrarVentana(cargador, "Registrar asistencia extemporánea", txtNombre);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error",
                    "Error al cargar la ventana de asistencia extemporanea",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cerrar(ActionEvent evento) {
        Navegador.cerrarVentana(txtNombre);
    }
}
