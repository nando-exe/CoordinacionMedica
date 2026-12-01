package coordinacionmedica.controlador;

import coordinacionmedica.modelo.correo.CorreoSimulado;
import coordinacionmedica.modelo.dao.GestionPersonalMemoriaDAO;
import coordinacionmedica.servicio.GestionPersonalService;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionException;
import coordinacionmedica.servicio.pojo.IntegrantePersonal;
import coordinacionmedica.servicio.pojo.enumeraciones.CampoPersonal;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoBajaPersonal;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoEnvioCredenciales;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoModificacionPersonal;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoRegistroPersonal;
import coordinacionmedica.servicio.pojo.enumeraciones.RolPersonal;
import coordinacionmedica.utilidades.Utilidades;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.stage.Stage;

/**
 * Controlador de GestionarPersonalView. Funciona en modo registro (CU-19) o en modo edicion
 * (CU-20), segun se llame o no a inicializarEdicion.
 *
 * @author Lily Reyes Javier Yajseel
 */
public class GestionarPersonalController implements Initializable {

    private static final String ESTILO_CAMPO_CON_ERROR = "-fx-border-color: #c62828;";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Este campo es obligatorio";

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidoPaterno;
    @FXML
    private TextField txtApellidoMaterno;
    @FXML
    private TextField txtCorreo;
    @FXML
    private ComboBox<RolPersonal> cbRol;
    @FXML
    private TextField txtEspecialidad;
    @FXML
    private Label lblErrorNombre;
    @FXML
    private Label lblErrorApellidoPaterno;
    @FXML
    private Label lblErrorCorreo;
    @FXML
    private Label lblErrorRol;
    @FXML
    private Label lblErrorEspecialidad;
    @FXML
    private Button btnRegistrar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnReenviar;
    @FXML
    private Button btnDarDeBaja;

    private GestionPersonalService personalService;
    private IntegrantePersonal personalRegistrado;
    private IntegrantePersonal personalOriginal;
    private String nombreUsuarioEnSesion;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        // Al existir la base de datos y el servidor de correo solo se cambian estas dos clases
        personalService = new GestionPersonalService(new GestionPersonalMemoriaDAO(), new CorreoSimulado());
        cbRol.setItems(FXCollections.observableArrayList(RolPersonal.values()));
        cbRol.valueProperty().addListener((observable, anterior, nuevo) ->
                habilitarEspecialidadSoloParaTutor(nuevo));
        limitarLongitud(txtNombre, IntegrantePersonal.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtApellidoPaterno, IntegrantePersonal.LONGITUD_MAXIMA_APELLIDO);
        limitarLongitud(txtApellidoMaterno, IntegrantePersonal.LONGITUD_MAXIMA_APELLIDO);
        limitarLongitud(txtCorreo, IntegrantePersonal.LONGITUD_MAXIMA_CORREO);
        limitarLongitud(txtEspecialidad, IntegrantePersonal.LONGITUD_MAXIMA_ESPECIALIDAD);
    }

    /**
     * Pone el formulario en modo edicion con los datos actuales del integrante (CU-20).
     */
    public void inicializarEdicion(IntegrantePersonal personal, String nombreUsuarioEnSesion) {
        personalOriginal = personal;
        this.nombreUsuarioEnSesion = nombreUsuarioEnSesion;
        lblTitulo.setText("Editar personal");
        txtNombre.setText(personal.obtenerNombre());
        txtApellidoPaterno.setText(personal.obtenerApellidoPaterno());
        txtApellidoMaterno.setText(personal.obtenerApellidoMaterno());
        txtCorreo.setText(personal.obtenerCorreo());
        cbRol.setValue(personal.obtenerRol());
        txtEspecialidad.setText(personal.obtenerEspecialidad());
        btnRegistrar.setText("Guardar");
        btnDarDeBaja.setVisible(true);
        btnDarDeBaja.setManaged(true);
    }

    @FXML
    private void guardarPersonal(ActionEvent evento) {
        limpiarErrores();
        IntegrantePersonal personal = construirPersonalDesdeFormulario();
        try {
            if (personalOriginal == null) {
                procesarResultadoDeRegistro(personalService.registrarPersonal(personal),
                        personal);
            } else {
                procesarResultadoDeModificacion(
                        personalService.modificarPersonal(personalOriginal, personal),
                        personal);
            }
        } catch (ConfirmacionTransaccionException excepcion) {
            informarErrorAlConfirmar();
        } catch (SQLException excepcion) {
            informarErrorDeBaseDeDatos();
        }
    }

    @FXML
    private void darDeBajaPersonal(ActionEvent evento) {
        if (!confirmarBaja()) {
            return;
        }
        try {
            ResultadoBajaPersonal resultado = personalService.darDeBajaPersonal(
                    personalOriginal.obtenerIdPersonal(), nombreUsuarioEnSesion);
            procesarResultadoDeBaja(resultado);
        } catch (ConfirmacionTransaccionException excepcion) {
            informarErrorAlConfirmar();
        } catch (SQLException excepcion) {
            informarErrorDeBaseDeDatos();
        }
    }

    @FXML
    private void reenviarCredenciales(ActionEvent evento) {
        try {
            ResultadoEnvioCredenciales resultado =
                    personalService.reenviarCredenciales(personalRegistrado);
            if (resultado == ResultadoEnvioCredenciales.ENVIADAS) {
                Utilidades.generarAlerta(obtenerTituloDeAlertas(),
                        "Credenciales enviadas con éxito", Alert.AlertType.INFORMATION);
                cerrarVentana();
            } else {
                informarEnvioPendiente();
            }
        } catch (SQLException excepcion) {
            informarErrorDeBaseDeDatos();
        }
    }

    @FXML
    private void cancelarRegistro(ActionEvent evento) {
        if (personalRegistrado == null) {
            limpiarFormulario();
            Utilidades.generarAlerta(obtenerTituloDeAlertas(), "Operación cancelada",
                    Alert.AlertType.INFORMATION);
        }
        cerrarVentana();
    }

    private void procesarResultadoDeRegistro(ResultadoRegistroPersonal resultado,
            IntegrantePersonal personal) {
        switch (resultado) {
            case CAMPOS_INCOMPLETOS:
                resaltarCamposIncompletos(personal);
                break;
            case CORREO_INVALIDO:
                marcarCampoConError(txtCorreo, lblErrorCorreo, "Ingresa un correo válido");
                break;
            case CORREO_DUPLICADO:
                Utilidades.generarAlerta("Correo duplicado",
                        "El correo ya está registrado en otra cuenta."
                        + "\nCorrígelo e inténtalo nuevamente.", Alert.AlertType.WARNING);
                marcarCampoConError(txtCorreo, lblErrorCorreo, "Correo ya registrado");
                break;
            case REGISTRADO:
                Utilidades.generarAlerta(obtenerTituloDeAlertas(),
                        "Personal registrado con éxito", Alert.AlertType.INFORMATION);
                cerrarVentana();
                break;
            case REGISTRADO_CON_ENVIO_PENDIENTE:
                personalRegistrado = personal;
                informarEnvioPendiente();
                bloquearFormularioYOfrecerReenvio();
                break;
            default:
                break;
        }
    }

    private void procesarResultadoDeModificacion(ResultadoModificacionPersonal resultado,
            IntegrantePersonal personal) {
        switch (resultado) {
            case CAMPOS_INCOMPLETOS:
                resaltarCamposIncompletos(personal);
                break;
            case CORREO_INVALIDO:
                marcarCampoConError(txtCorreo, lblErrorCorreo, "Ingresa un correo válido");
                break;
            case CORREO_DUPLICADO:
                Utilidades.generarAlerta("Correo duplicado",
                        "El correo pertenece a otra cuenta.\nCorrígelo e inténtalo nuevamente.",
                        Alert.AlertType.WARNING);
                marcarCampoConError(txtCorreo, lblErrorCorreo, "Correo ya registrado");
                break;
            case TUTOR_CON_ESTUDIANTES:
                Utilidades.generarAlerta("Estudiantes asignados",
                        "Este Tutor tiene estudiantes activos asignados."
                        + "\nReasígnalos antes de cambiar su rol.", Alert.AlertType.WARNING);
                break;
            case MODIFICADO:
                Utilidades.generarAlerta(obtenerTituloDeAlertas(),
                        "Datos actualizados correctamente", Alert.AlertType.INFORMATION);
                cerrarVentana();
                break;
            default:
                break;
        }
    }

    private void procesarResultadoDeBaja(ResultadoBajaPersonal resultado) {
        switch (resultado) {
            case DADO_DE_BAJA:
                Utilidades.generarAlerta(obtenerTituloDeAlertas(),
                        "Baja realizada con éxito", Alert.AlertType.INFORMATION);
                break;
            case PERSONAL_NO_DISPONIBLE:
                Utilidades.generarAlerta("Personal no disponible",
                        "La cuenta ya no está activa.", Alert.AlertType.WARNING);
                break;
            case CUENTA_PROPIA:
                Utilidades.generarAlerta("Operación no permitida",
                        "No puedes dar de baja tu propia cuenta.", Alert.AlertType.WARNING);
                break;
            case TUTOR_CON_ESTUDIANTES:
                Utilidades.generarAlerta("Estudiantes asignados",
                        "Deben reasignarse los estudiantes del Tutor antes de la baja.",
                        Alert.AlertType.WARNING);
                break;
            default:
                break;
        }
        cerrarVentana();
    }

    private boolean confirmarBaja() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Baja de personal");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Seguro que deseas dar de baja a "
                + personalOriginal.obtenerNombre() + " "
                + personalOriginal.obtenerApellidoPaterno() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private String obtenerTituloDeAlertas() {
        return personalOriginal == null ? "Registro de personal" : "Modificación de personal";
    }

    // EX03: la cuenta ya existe, solo falta enviar las credenciales
    private void informarEnvioPendiente() {
        Utilidades.generarAlerta("Credenciales pendientes",
                "El personal fue registrado, pero no se pudieron enviar las credenciales al "
                + "correo.\nPuedes reenviarlas con el botón «Reenviar credenciales».",
                Alert.AlertType.WARNING);
    }

    private void bloquearFormularioYOfrecerReenvio() {
        txtNombre.setDisable(true);
        txtApellidoPaterno.setDisable(true);
        txtApellidoMaterno.setDisable(true);
        txtCorreo.setDisable(true);
        cbRol.setDisable(true);
        txtEspecialidad.setDisable(true);
        btnRegistrar.setDisable(true);
        btnCancelar.setText("Cerrar");
        btnReenviar.setVisible(true);
        btnReenviar.setManaged(true);
    }

    private void habilitarEspecialidadSoloParaTutor(RolPersonal rol) {
        boolean esTutor = rol == RolPersonal.TUTOR;
        txtEspecialidad.setDisable(!esTutor);
        if (!esTutor) {
            txtEspecialidad.clear();
            txtEspecialidad.setStyle("");
            lblErrorEspecialidad.setText("");
        }
    }

    private IntegrantePersonal construirPersonalDesdeFormulario() {
        IntegrantePersonal personal = new IntegrantePersonal();
        if (personalOriginal != null) {
            personal.establecerIdPersonal(personalOriginal.obtenerIdPersonal());
            personal.establecerEstaActivo(true);
        }
        personal.establecerNombre(txtNombre.getText());
        personal.establecerApellidoPaterno(txtApellidoPaterno.getText());
        personal.establecerApellidoMaterno(txtApellidoMaterno.getText());
        personal.establecerCorreo(txtCorreo.getText());
        personal.establecerRol(cbRol.getValue());
        personal.establecerEspecialidad(txtEspecialidad.getText());
        return personal;
    }

    private void resaltarCamposIncompletos(IntegrantePersonal personal) {
        List<CampoPersonal> campos = personalService.obtenerCamposIncompletos(personal);
        if (campos.contains(CampoPersonal.NOMBRE)) {
            marcarCampoConError(txtNombre, lblErrorNombre, MENSAJE_CAMPO_OBLIGATORIO);
        }
        if (campos.contains(CampoPersonal.APELLIDO_PATERNO)) {
            marcarCampoConError(txtApellidoPaterno, lblErrorApellidoPaterno,
                    MENSAJE_CAMPO_OBLIGATORIO);
        }
        if (campos.contains(CampoPersonal.CORREO)) {
            marcarCampoConError(txtCorreo, lblErrorCorreo, MENSAJE_CAMPO_OBLIGATORIO);
        }
        if (campos.contains(CampoPersonal.ROL)) {
            cbRol.setStyle(ESTILO_CAMPO_CON_ERROR);
            lblErrorRol.setText(MENSAJE_CAMPO_OBLIGATORIO);
        }
        if (campos.contains(CampoPersonal.ESPECIALIDAD)) {
            marcarCampoConError(txtEspecialidad, lblErrorEspecialidad,
                    MENSAJE_CAMPO_OBLIGATORIO);
        }
    }

    private void marcarCampoConError(TextInputControl campo, Label etiquetaError,
            String mensaje) {
        campo.setStyle(ESTILO_CAMPO_CON_ERROR);
        etiquetaError.setText(mensaje);
    }

    private void limpiarErrores() {
        txtNombre.setStyle("");
        txtApellidoPaterno.setStyle("");
        txtCorreo.setStyle("");
        cbRol.setStyle("");
        txtEspecialidad.setStyle("");
        lblErrorNombre.setText("");
        lblErrorApellidoPaterno.setText("");
        lblErrorCorreo.setText("");
        lblErrorRol.setText("");
        lblErrorEspecialidad.setText("");
    }

    private void limpiarFormulario() {
        limpiarErrores();
        txtNombre.clear();
        txtApellidoPaterno.clear();
        txtApellidoMaterno.clear();
        txtCorreo.clear();
        cbRol.setValue(null);
        txtEspecialidad.clear();
    }

    private void limitarLongitud(TextInputControl campo, int longitudMaxima) {
        campo.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().length() <= longitudMaxima ? cambio : null));
    }

    private void informarErrorDeBaseDeDatos() {
        Utilidades.generarAlerta("Error",
                "Error de base de datos. La operación no fue realizada.",
                Alert.AlertType.ERROR);
        cerrarVentana();
    }

    private void informarErrorAlConfirmar() {
        Utilidades.generarAlerta("Error",
                "No se pudo confirmar el registro. Los cambios fueron revertidos.",
                Alert.AlertType.ERROR);
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
