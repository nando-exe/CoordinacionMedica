package coordinacionmedica.controlador;

import coordinacionmedica.modelo.correo.CorreoSimulado;
import coordinacionmedica.modelo.dao.IntegrantePersonalDAO;
import coordinacionmedica.servicio.PersonalServicio;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.entidad.IntegrantePersonal;
import coordinacionmedica.servicio.entidad.enumeracion.CampoPersonal;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoEnvioCredenciales;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoModificacionPersonal;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroPersonal;
import coordinacionmedica.servicio.entidad.enumeracion.RolPersonal;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.stage.Stage;

/**
 * @author yajseel
 */
public class GestionarPersonalController implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(GestionarPersonalController.class.getName());
    private static final String ESTILO_CAMPO_CON_ERROR = "-fx-border-color: #c62828;";
    private static final String TITULO_ERROR = "Error";
    private static final String TITULO_REGISTRO = "Registro de personal";
    private static final String TITULO_MODIFICACION = "Modificación de personal";
    private static final String TITULO_CORREO_DUPLICADO = "Correo duplicado";
    private static final String TITULO_CREDENCIALES_PENDIENTES = "Credenciales pendientes";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Este campo es obligatorio";
    private static final String MENSAJE_FALTA_APELLIDO = "Captura al menos el apellido paterno";
    private static final String MENSAJE_SOLO_LETRAS = "Solo se permiten letras y espacios";
    private static final String MENSAJE_CORREO_INVALIDO = "Ingresa un correo válido";
    private static final String MENSAJE_CORREO_YA_REGISTRADO = "Correo ya registrado";
    private static final String MENSAJE_CORREGIR = "\nCorrígelo e inténtalo nuevamente.";
    private static final String MENSAJE_CORREO_DUPLICADO_REGISTRO =
            "El correo ya está registrado." + MENSAJE_CORREGIR;
    private static final String MENSAJE_CORREO_DUPLICADO_MODIFICACION =
            "El correo pertenece a otro integrante activo." + MENSAJE_CORREGIR;
    private static final String MENSAJE_TUTOR_CON_ESTUDIANTES =
            "Reasigna sus estudiantes antes de cambiar el rol";
    private static final String MENSAJE_PERSONAL_REGISTRADO = "Personal registrado con éxito";
    private static final String FORMATO_CREDENCIALES =
            "\n\nUsuario: %s\nContraseña temporal: %s";
    private static final String FORMATO_CREDENCIALES_ENVIADAS = "\nEnviadas a: %s";
    private static final String MENSAJE_DATOS_ACTUALIZADOS = "Datos actualizados correctamente";
    private static final String MENSAJE_CREDENCIALES_ENVIADAS = "Credenciales enviadas con éxito";
    private static final String MENSAJE_OPERACION_CANCELADA = "Operación cancelada";
    private static final String MENSAJE_ENVIO_PENDIENTE =
            "El personal fue registrado, pero no se pudieron enviar las credenciales al " +
            "correo.\nPuedes reenviarlas con el botón «Reenviar credenciales».";
    private static final String MENSAJE_ERROR_DE_BASE_DE_DATOS =
            "Error de base de datos. La operación no fue realizada.";
    private static final String MENSAJE_ERROR_AL_CONFIRMAR =
            "No se pudo confirmar la operación. Los cambios fueron revertidos.";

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
    private ComboBox<RolPersonal> cmbRol;
    @FXML
    private Label lblErrorNombre;
    @FXML
    private Label lblErrorApellidos;
    @FXML
    private Label lblErrorCorreo;
    @FXML
    private Label lblErrorRol;
    @FXML
    private Button btnRegistrar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnReenviar;

    private PersonalServicio personalServicio;
    private IntegrantePersonal personalRegistrado;
    private IntegrantePersonal personalOriginal;

    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        personalServicio = new PersonalServicio(new IntegrantePersonalDAO(), new CorreoSimulado());
        cmbRol.setItems(FXCollections.observableArrayList(RolPersonal.values()));
        limitarLongitud(txtNombre, IntegrantePersonal.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtApellidoPaterno, IntegrantePersonal.LONGITUD_MAXIMA_APELLIDO);
        limitarLongitud(txtApellidoMaterno, IntegrantePersonal.LONGITUD_MAXIMA_APELLIDO);
        limitarLongitud(txtCorreo, IntegrantePersonal.LONGITUD_MAXIMA_CORREO);
    }

    public void inicializarEdicion(IntegrantePersonal personal) {
        personalOriginal = personal;
        lblTitulo.setText("Modificar personal");
        txtNombre.setText(personal.obtenerNombre());
        txtApellidoPaterno.setText(personal.obtenerApellidoPaterno());
        txtApellidoMaterno.setText(personal.obtenerApellidoMaterno());
        txtCorreo.setText(personal.obtenerCorreo());
        cmbRol.setValue(personal.obtenerRol());
        btnRegistrar.setText("Guardar");
    }

    @FXML
    private void guardarPersonal(ActionEvent evento) {
        limpiarErrores();
        IntegrantePersonal personal = construirPersonalDesdeFormulario();
        ResultadoRegistroPersonal resultadoDeRegistro = null;
        ResultadoModificacionPersonal resultadoDeModificacion = null;
        try {
            if (personalOriginal == null) {
                resultadoDeRegistro = personalServicio.registrarPersonal(personal);
            } else {
                resultadoDeModificacion =
                        personalServicio.modificarPersonal(personalOriginal, personal);
            }
        } catch (ConfirmacionTransaccionExcepcion excepcion) {
            informarErrorYCerrar(MENSAJE_ERROR_AL_CONFIRMAR, excepcion);
            return;
        } catch (SQLException excepcion) {
            informarErrorYCerrar(MENSAJE_ERROR_DE_BASE_DE_DATOS, excepcion);
            return;
        }
        if (resultadoDeRegistro != null) {
            procesarResultadoDeRegistro(resultadoDeRegistro, personal);
        } else {
            procesarResultadoDeModificacion(resultadoDeModificacion, personal);
        }
    }

    @FXML
    private void reenviarCredenciales(ActionEvent evento) {
        ResultadoEnvioCredenciales resultado;
        try {
            resultado = personalServicio.reenviarCredenciales(personalRegistrado);
        } catch (SQLException excepcion) {
            informarErrorYCerrar(MENSAJE_ERROR_DE_BASE_DE_DATOS, excepcion);
            return;
        }
        if (resultado == ResultadoEnvioCredenciales.ENVIADAS) {
            Utilidad.generarAlerta(obtenerTituloDeAlertas(), MENSAJE_CREDENCIALES_ENVIADAS,
                    Alert.AlertType.INFORMATION);
            cerrarVentana();
        } else {
            informarEnvioPendiente();
        }
    }

    @FXML
    private void cancelarRegistro(ActionEvent evento) {
        if (personalOriginal == null && personalRegistrado == null) {
            limpiarFormulario();
            Utilidad.generarAlerta(obtenerTituloDeAlertas(), MENSAJE_OPERACION_CANCELADA,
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
            case NOMBRE_INVALIDO:
                resaltarNombresInvalidos(personal);
                break;
            case CORREO_INVALIDO:
                marcarCampoConError(txtCorreo, lblErrorCorreo, MENSAJE_CORREO_INVALIDO);
                break;
            case CORREO_DUPLICADO:
                informarCorreoDuplicado(MENSAJE_CORREO_DUPLICADO_REGISTRO);
                break;
            case REGISTRADO:
                Utilidad.generarAlerta(TITULO_REGISTRO, MENSAJE_PERSONAL_REGISTRADO +
                        describirCredenciales(personal) +
                        String.format(FORMATO_CREDENCIALES_ENVIADAS, personal.obtenerCorreo()),
                        Alert.AlertType.INFORMATION);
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
            case NOMBRE_INVALIDO:
                resaltarNombresInvalidos(personal);
                break;
            case CORREO_INVALIDO:
                marcarCampoConError(txtCorreo, lblErrorCorreo, MENSAJE_CORREO_INVALIDO);
                break;
            case CORREO_DUPLICADO:
                informarCorreoDuplicado(MENSAJE_CORREO_DUPLICADO_MODIFICACION);
                break;
            case TUTOR_CON_ESTUDIANTES:
                cmbRol.setStyle(ESTILO_CAMPO_CON_ERROR);
                lblErrorRol.setText(MENSAJE_TUTOR_CON_ESTUDIANTES);
                break;
            case MODIFICADO:
                Utilidad.generarAlerta(TITULO_MODIFICACION, MENSAJE_DATOS_ACTUALIZADOS,
                        Alert.AlertType.INFORMATION);
                cerrarVentana();
                break;
            default:
                break;
        }
    }

    private String obtenerTituloDeAlertas() {
        return personalOriginal == null ? TITULO_REGISTRO : TITULO_MODIFICACION;
    }

    private void informarCorreoDuplicado(String mensaje) {
        Utilidad.generarAlerta(TITULO_CORREO_DUPLICADO, mensaje, Alert.AlertType.WARNING);
        marcarCampoConError(txtCorreo, lblErrorCorreo, MENSAJE_CORREO_YA_REGISTRADO);
    }

    private void informarEnvioPendiente() {
        Utilidad.generarAlerta(TITULO_CREDENCIALES_PENDIENTES, MENSAJE_ENVIO_PENDIENTE +
                describirCredenciales(personalRegistrado), Alert.AlertType.WARNING);
    }

    private String describirCredenciales(IntegrantePersonal personal) {
        return String.format(FORMATO_CREDENCIALES, personal.obtenerNombreUsuario(),
                personal.obtenerContrasenaTemporal());
    }

    private void bloquearFormularioYOfrecerReenvio() {
        txtNombre.setDisable(true);
        txtApellidoPaterno.setDisable(true);
        txtApellidoMaterno.setDisable(true);
        txtCorreo.setDisable(true);
        cmbRol.setDisable(true);
        btnRegistrar.setDisable(true);
        btnCancelar.setText("Cerrar");
        btnReenviar.setVisible(true);
        btnReenviar.setManaged(true);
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
        personal.establecerRol(cmbRol.getValue());
        personal.establecerEspecialidad(personalOriginal == null ? "" :
                personalOriginal.obtenerEspecialidad());
        return personal;
    }

    private void resaltarCamposIncompletos(IntegrantePersonal personal) {
        List<CampoPersonal> campos = personalServicio.obtenerCamposIncompletos(personal);
        if (campos.contains(CampoPersonal.NOMBRE)) {
            marcarCampoConError(txtNombre, lblErrorNombre, MENSAJE_CAMPO_OBLIGATORIO);
        }
        if (campos.contains(CampoPersonal.APELLIDOS)) {
            marcarCampoConError(txtApellidoPaterno, lblErrorApellidos, MENSAJE_FALTA_APELLIDO);
        }
        if (campos.contains(CampoPersonal.CORREO)) {
            marcarCampoConError(txtCorreo, lblErrorCorreo, MENSAJE_CAMPO_OBLIGATORIO);
        }
        if (campos.contains(CampoPersonal.ROL)) {
            cmbRol.setStyle(ESTILO_CAMPO_CON_ERROR);
            lblErrorRol.setText(MENSAJE_CAMPO_OBLIGATORIO);
        }
    }

    private void resaltarNombresInvalidos(IntegrantePersonal personal) {
        List<CampoPersonal> campos = personalServicio.obtenerCamposConNombreInvalido(personal);
        if (campos.contains(CampoPersonal.NOMBRE)) {
            marcarCampoConError(txtNombre, lblErrorNombre, MENSAJE_SOLO_LETRAS);
        }
        if (campos.contains(CampoPersonal.APELLIDOS)) {
            txtApellidoMaterno.setStyle(ESTILO_CAMPO_CON_ERROR);
            marcarCampoConError(txtApellidoPaterno, lblErrorApellidos, MENSAJE_SOLO_LETRAS);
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
        txtApellidoMaterno.setStyle("");
        txtCorreo.setStyle("");
        cmbRol.setStyle("");
        lblErrorNombre.setText("");
        lblErrorApellidos.setText("");
        lblErrorCorreo.setText("");
        lblErrorRol.setText("");
    }

    private void limpiarFormulario() {
        limpiarErrores();
        txtNombre.clear();
        txtApellidoPaterno.clear();
        txtApellidoMaterno.clear();
        txtCorreo.clear();
        cmbRol.setValue(null);
    }

    private void limitarLongitud(TextInputControl campo, int longitudMaxima) {
        campo.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().length() <= longitudMaxima ? cambio : null));
    }

    private void informarErrorYCerrar(String mensaje, SQLException excepcion) {
        REGISTRADOR.log(Level.SEVERE, mensaje, excepcion);
        Utilidad.generarAlerta(TITULO_ERROR, mensaje, Alert.AlertType.ERROR);
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
