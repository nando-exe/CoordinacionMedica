package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.EstudianteServicio;
import coordinacionmedica.servicio.UsuarioServicio;
import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Persona;
import coordinacionmedica.servicio.interfaz.IObservadorEstudiante;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

/**
 * @author andre
 */
public class FormularioEstudianteController implements Initializable {

    private static final int EDAD_MINIMA = 18;
    private static final int ANIO_RESIDENCIA_MINIMO = 1;
    private static final int ANIO_RESIDENCIA_MAXIMO = 4;
    private static final String PATRON_TELEFONO = "[0-9]{10}";

    private IObservadorEstudiante observador;
    private EstudianteServicio estudianteServicio;

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidoPaterno;
    @FXML
    private TextField txtApellidoMaterno;
    @FXML
    private TextField txtMatricula;
    @FXML
    private DatePicker dpFechaNacimiento;
    @FXML
    private RadioButton rbHombre;
    @FXML
    private ToggleGroup tgSexo;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtAnioResidencia;
    @FXML
    private TextField txtContrasenia;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        estudianteServicio = new EstudianteServicio(new EstudianteDAO(), new UsuarioDAO());
    }

    public void recibirObservador(IObservadorEstudiante observador) {
        this.observador = observador;
    }

    /* Sección: registro del estudiante */
    @FXML
    private void guardarRegistro(ActionEvent evento) {
        if (verificarCamposCompletos() && verificarSiEsMayorDeEdad() &&
                verificarAnioResidencia() && verificarTelefono()) {
            registrarEstudiante();
        }
    }

    @FXML
    private void cancelarRegistro(ActionEvent evento) {
        Navegador.cerrarVentana(txtNombre);
    }

    private void registrarEstudiante() {
        try {
            if (estudianteServicio.verificarSiExisteMatricula(txtMatricula.getText().trim())) {
                Utilidad.generarAlerta("Lo sentimos", "El estudiante ya se encuentra registrado",
                        Alert.AlertType.WARNING);
                return;
            }
            Estudiante estudianteRegistrado = estudianteServicio.registrarEstudiante(
                    txtContrasenia.getText(), construirEstudiante());
            Utilidad.generarAlerta("Registro exitoso", "Estudiante registrado exitosamente." +
                    construirMensajeUsuario(estudianteRegistrado), Alert.AlertType.INFORMATION);
            notificarRegistro(estudianteRegistrado);
            Navegador.cerrarVentana(txtNombre);
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo registrar al estudiante",
                    Alert.AlertType.ERROR);
        }
    }

    private Estudiante construirEstudiante() {
        Persona persona = new Persona();
        persona.establecerNombre(txtNombre.getText().trim());
        persona.establecerApellidoPaterno(txtApellidoPaterno.getText().trim());
        persona.establecerApellidoMaterno(txtApellidoMaterno.getText().trim());
        Estudiante estudiante = new Estudiante();
        estudiante.establecerPersona(persona);
        estudiante.establecerMatricula(txtMatricula.getText().trim());
        estudiante.establecerAnioResidencia(Integer.parseInt(txtAnioResidencia.getText().trim()));
        estudiante.establecerFechaNacimiento(dpFechaNacimiento.getValue());
        estudiante.establecerSexo(rbHombre.isSelected() ? "MASCULINO" : "FEMENINO");
        estudiante.establecerTelefono(txtTelefono.getText().trim());
        return estudiante;
    }

    /* Sección: validación de los datos capturados */
    private boolean verificarCamposCompletos() {
        boolean estanCompletos = !verificarSiEstaVacio(txtNombre) &&
                !verificarSiEstaVacio(txtApellidoPaterno) &&
                !verificarSiEstaVacio(txtApellidoMaterno) &&
                !verificarSiEstaVacio(txtMatricula) &&
                dpFechaNacimiento.getValue() != null &&
                tgSexo.getSelectedToggle() != null &&
                !verificarSiEstaVacio(txtTelefono) &&
                !verificarSiEstaVacio(txtAnioResidencia) &&
                !txtContrasenia.getText().isEmpty();
        if (!estanCompletos) {
            Utilidad.generarAlerta("Campos vacios",
                    "Todos los campos son obligatorios, por favor rellénalos",
                    Alert.AlertType.WARNING);
        }
        return estanCompletos;
    }

    private boolean verificarSiEstaVacio(TextField campo) {
        return campo.getText() == null || campo.getText().trim().isEmpty();
    }

    private boolean verificarSiEsMayorDeEdad() {
        LocalDate fechaLimite = LocalDate.now().minusYears(EDAD_MINIMA);
        if (dpFechaNacimiento.getValue().isAfter(fechaLimite)) {
            Utilidad.generarAlerta("Fecha invalida",
                    "El estudiante debe ser mayor a " + EDAD_MINIMA + " años",
                    Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private boolean verificarAnioResidencia() {
        try {
            int anioResidencia = Integer.parseInt(txtAnioResidencia.getText().trim());
            if (anioResidencia < ANIO_RESIDENCIA_MINIMO ||
                    anioResidencia > ANIO_RESIDENCIA_MAXIMO) {
                Utilidad.generarAlerta("Datos invalidos",
                        "El año de residencia debe ser un numero del " + ANIO_RESIDENCIA_MINIMO +
                        " al " + ANIO_RESIDENCIA_MAXIMO, Alert.AlertType.WARNING);
                return false;
            }
            return true;
        } catch (NumberFormatException excepcion) {
            Utilidad.generarAlerta("Datos invalidos", "El año de residencia debe ser un numero",
                    Alert.AlertType.WARNING);
            return false;
        }
    }

    private boolean verificarTelefono() {
        if (!txtTelefono.getText().trim().matches(PATRON_TELEFONO)) {
            Utilidad.generarAlerta("Telefono invalido",
                    "El telefono debe tener 10 numeros, sin espacios ni guiones",
                    Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    // El usuario lo genera el sistema al registrar; se consulta para informarlo
    private String construirMensajeUsuario(Estudiante estudianteRegistrado) {
        try {
            int idUsuario = estudianteRegistrado.obtenerPersona().obtenerIdUsuario();
            Optional<String> nombreUsuario =
                    new UsuarioServicio(new UsuarioDAO()).obtenerNombreUsuario(idUsuario);
            if (nombreUsuario.isPresent()) {
                return "\nUsuario asignado: " + nombreUsuario.get();
            }
        } catch (SQLException excepcion) {
            // El registro ya se guardo; solo no se puede mostrar el usuario generado
        }
        return "";
    }

    /* Sección: aviso a la lista de estudiantes */
    // Avisa al observador para que actualice su lista con el estudiante nuevo
    private void notificarRegistro(Estudiante estudianteRegistrado) {
        if (observador != null) {
            observador.obtenerResultadosEstudiante(estudianteRegistrado);
        }
    }
}
