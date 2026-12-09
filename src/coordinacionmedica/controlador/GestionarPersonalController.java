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

    /* Sección: inicialización y modo de edición */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        // El correo es simulado; para enviar correos reales solo se cambia CorreoSimulado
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

    /* Sección: acciones de los botones */
    @FXML
    private void guardarPersonal(ActionEvent evento) {
        limpiarErrores();
        IntegrantePersonal personal = construirPersonalDesdeFormulario();
        try {
            if (personalOriginal == null) {
                procesarResultadoDeRegistro(personalServicio.registrarPersonal(personal),
                        personal);
            } else {
                procesarResultadoDeModificacion(
                        personalServicio.modificarPersonal(personalOriginal, personal),
                        personal);
            }
        } catch (ConfirmacionTransaccionExcepcion excepcion) {
            informarErrorAlConfirmar();
        } catch (SQLException excepcion) {
            informarErrorDeBaseDeDatos();
        }
    }

    @FXML
    private void reenviarCredenciales(ActionEvent evento) {
        try {
            ResultadoEnvioCredenciales resultado =
                    personalServicio.reenviarCredenciales(personalRegistrado);
            if (resultado == ResultadoEnvioCredenciales.ENVIADAS) {
                Utilidad.generarAlerta(obtenerTituloDeAlertas(),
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
        // Al editar (FA01 de CU-20) solo se descartan los cambios, sin mensaje
        if (personalOriginal == null && personalRegistrado == null) {
            limpiarFormulario();
            Utilidad.generarAlerta(obtenerTituloDeAlertas(), "Operación cancelada",
                    Alert.AlertType.INFORMATION);
        }
        cerrarVentana();
    }

    /* Sección: resultados del registro y la modificación */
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
                Utilidad.generarAlerta("Correo duplicado",
                        "El correo ya está registrado." +
                        "\nCorrígelo e inténtalo nuevamente.", Alert.AlertType.WARNING);
                marcarCampoConError(txtCorreo, lblErrorCorreo, "Correo ya registrado");
                break;
            case REGISTRADO:
                Utilidad.generarAlerta(obtenerTituloDeAlertas(),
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
                Utilidad.generarAlerta("Correo duplicado",
                        "El correo pertenece a otro integrante activo." +
                        "\nCorrígelo e inténtalo nuevamente.",
                        Alert.AlertType.WARNING);
                marcarCampoConError(txtCorreo, lblErrorCorreo, "Correo ya registrado");
                break;
            case TUTOR_CON_ESTUDIANTES:
                cmbRol.setStyle(ESTILO_CAMPO_CON_ERROR);
                lblErrorRol.setText("Reasigna sus estudiantes antes de cambiar el rol");
                break;
            case MODIFICADO:
                Utilidad.generarAlerta(obtenerTituloDeAlertas(),
                        "Datos actualizados correctamente", Alert.AlertType.INFORMATION);
                cerrarVentana();
                break;
            default:
                break;
        }
    }

    private String obtenerTituloDeAlertas() {
        return personalOriginal == null ? "Registro de personal" : "Modificación de personal";
    }

    // EX03: la cuenta ya existe, solo falta enviar las credenciales
    private void informarEnvioPendiente() {
        Utilidad.generarAlerta("Credenciales pendientes",
                "El personal fue registrado, pero no se pudieron enviar las credenciales al " +
                "correo.\nPuedes reenviarlas con el botón «Reenviar credenciales».",
                Alert.AlertType.WARNING);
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

    /* Sección: lectura y validación del formulario */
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
        /* El formulario de CU-19 y CU-20 no captura especialidad; al editar se conserva la que
           ya tenía el Tutor para no borrarla de la pantalla de Asignar tutor */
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
            marcarCampoConError(txtApellidoPaterno, lblErrorApellidos,
                    "Captura al menos el apellido paterno");
        }
        if (campos.contains(CampoPersonal.CORREO)) {
            marcarCampoConError(txtCorreo, lblErrorCorreo, MENSAJE_CAMPO_OBLIGATORIO);
        }
        if (campos.contains(CampoPersonal.ROL)) {
            cmbRol.setStyle(ESTILO_CAMPO_CON_ERROR);
            lblErrorRol.setText(MENSAJE_CAMPO_OBLIGATORIO);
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

    /* Sección: avisos de error y cierre */
    private void informarErrorDeBaseDeDatos() {
        Utilidad.generarAlerta("Error",
                "Error de base de datos. La operación no fue realizada.",
                Alert.AlertType.ERROR);
        cerrarVentana();
    }

    private void informarErrorAlConfirmar() {
        Utilidad.generarAlerta("Error",
                "No se pudo confirmar el registro. Los cambios fueron revertidos.",
                Alert.AlertType.ERROR);
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
