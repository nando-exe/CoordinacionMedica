package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.GuardiaMemoriaDAO;
import coordinacionmedica.servicio.GuardiaService;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionException;
import coordinacionmedica.servicio.pojo.Guardia;
import coordinacionmedica.servicio.pojo.enumeraciones.CampoGuardia;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoBajaGuardia;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoModificacionGuardia;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoRegistroGuardia;
import coordinacionmedica.utilidades.Utilidades;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.stage.Stage;

/**
 * Controlador de GestionarGuardiaView. Funciona en modo registro (CU-16) o en modo edicion
 * (CU-17), segun se llame o no a inicializarEdicion.
 *
 * @author Lily Reyes Javier Yajseel
 */
public class GestionarGuardiaController implements Initializable {

    private static final String ESTILO_CAMPO_CON_ERROR = "-fx-border-color: #c62828;";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Este campo es obligatorio";

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private TextField txtHorario;
    @FXML
    private Label lblErrorNombre;
    @FXML
    private Label lblErrorDescripcion;
    @FXML
    private Label lblErrorHorario;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnDarDeBaja;

    private GuardiaService guardiaService;
    private Guardia guardiaOriginal;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        // Al existir la base de datos solo se cambia GuardiaMemoriaDAO por GuardiaDAO
        guardiaService = new GuardiaService(new GuardiaMemoriaDAO());
        limitarLongitud(txtNombre, Guardia.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtDescripcion, Guardia.LONGITUD_MAXIMA_DESCRIPCION);
        limitarLongitud(txtHorario, Guardia.LONGITUD_MAXIMA_HORARIO);
    }

    /**
     * Pone el formulario en modo edicion con los datos actuales de la guardia (CU-17).
     */
    public void inicializarEdicion(Guardia guardia) {
        guardiaOriginal = guardia;
        lblTitulo.setText("Editar guardia");
        txtNombre.setText(guardia.obtenerNombre());
        txtDescripcion.setText(guardia.obtenerDescripcion());
        txtHorario.setText(guardia.obtenerHorario());
        btnDarDeBaja.setVisible(true);
        btnDarDeBaja.setManaged(true);
    }

    @FXML
    private void guardarGuardia(ActionEvent evento) {
        limpiarErrores();
        Guardia guardia = construirGuardiaDesdeFormulario();
        try {
            if (guardiaOriginal == null) {
                procesarResultadoDeRegistro(guardiaService.registrarGuardia(guardia), guardia);
            } else {
                procesarResultadoDeModificacion(
                        guardiaService.modificarGuardia(guardiaOriginal, guardia), guardia);
            }
        } catch (ConfirmacionTransaccionException excepcion) {
            informarErrorAlConfirmar();
        } catch (SQLException excepcion) {
            informarErrorDeBaseDeDatos();
        }
    }

    @FXML
    private void darDeBajaGuardia(ActionEvent evento) {
        if (!confirmarBaja()) {
            return;
        }
        try {
            ResultadoBajaGuardia resultado =
                    guardiaService.darDeBajaGuardia(guardiaOriginal.obtenerIdGuardia());
            procesarResultadoDeBaja(resultado);
        } catch (ConfirmacionTransaccionException excepcion) {
            informarErrorAlConfirmar();
        } catch (SQLException excepcion) {
            informarErrorDeBaseDeDatos();
        }
    }

    @FXML
    private void cancelarRegistro(ActionEvent evento) {
        limpiarFormulario();
        Utilidades.generarAlerta(obtenerTituloDeAlertas(), "Operación cancelada",
                Alert.AlertType.INFORMATION);
        cerrarVentana();
    }

    private void procesarResultadoDeRegistro(ResultadoRegistroGuardia resultado,
            Guardia guardia) {
        switch (resultado) {
            case CAMPOS_INCOMPLETOS:
                resaltarCamposIncompletos(guardia);
                break;
            case GUARDIA_DUPLICADA:
                informarGuardiaDuplicada();
                break;
            case REGISTRADA:
                Utilidades.generarAlerta("Registro de guardia",
                        "Guardia registrada con éxito", Alert.AlertType.INFORMATION);
                cerrarVentana();
                break;
            default:
                break;
        }
    }

    private void procesarResultadoDeModificacion(ResultadoModificacionGuardia resultado,
            Guardia guardia) {
        switch (resultado) {
            case CAMPOS_INCOMPLETOS:
                resaltarCamposIncompletos(guardia);
                break;
            case SIN_CAMBIOS:
                Utilidades.generarAlerta("Modificación de guardia",
                        "No se detectaron cambios para guardar", Alert.AlertType.INFORMATION);
                break;
            case GUARDIA_DUPLICADA:
                informarGuardiaDuplicada();
                break;
            case MODIFICADA:
                Utilidades.generarAlerta("Modificación de guardia",
                        "Guardia modificada con éxito", Alert.AlertType.INFORMATION);
                cerrarVentana();
                break;
            default:
                break;
        }
    }

    private void procesarResultadoDeBaja(ResultadoBajaGuardia resultado) {
        switch (resultado) {
            case DADA_DE_BAJA:
                Utilidades.generarAlerta("Baja de guardia",
                        "Guardia dada de baja con éxito", Alert.AlertType.INFORMATION);
                break;
            case GUARDIA_NO_DISPONIBLE:
                Utilidades.generarAlerta("Guardia no disponible",
                        "La guardia ya no está activa.", Alert.AlertType.WARNING);
                break;
            default:
                break;
        }
        cerrarVentana();
    }

    private boolean confirmarBaja() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Baja de guardia");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Seguro que deseas dar de baja la guardia \""
                + guardiaOriginal.obtenerNombre() + "\"?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private void informarGuardiaDuplicada() {
        Utilidades.generarAlerta("Guardia duplicada",
                "Ya existe una guardia con el mismo nombre y horario."
                + "\nCorrige los datos e inténtalo nuevamente.",
                Alert.AlertType.WARNING);
    }

    private String obtenerTituloDeAlertas() {
        return guardiaOriginal == null ? "Registro de guardia" : "Modificación de guardia";
    }

    private Guardia construirGuardiaDesdeFormulario() {
        Guardia guardia = new Guardia();
        if (guardiaOriginal != null) {
            guardia.establecerIdGuardia(guardiaOriginal.obtenerIdGuardia());
        }
        guardia.establecerNombre(txtNombre.getText());
        guardia.establecerDescripcion(txtDescripcion.getText());
        guardia.establecerHorario(txtHorario.getText());
        return guardia;
    }

    private void resaltarCamposIncompletos(Guardia guardia) {
        List<CampoGuardia> camposIncompletos = guardiaService.obtenerCamposIncompletos(guardia);
        if (camposIncompletos.contains(CampoGuardia.NOMBRE)) {
            marcarCampoConError(txtNombre, lblErrorNombre);
        }
        if (camposIncompletos.contains(CampoGuardia.DESCRIPCION)) {
            marcarCampoConError(txtDescripcion, lblErrorDescripcion);
        }
        if (camposIncompletos.contains(CampoGuardia.HORARIO)) {
            marcarCampoConError(txtHorario, lblErrorHorario);
        }
    }

    private void marcarCampoConError(TextInputControl campo, Label etiquetaError) {
        campo.setStyle(ESTILO_CAMPO_CON_ERROR);
        etiquetaError.setText(MENSAJE_CAMPO_OBLIGATORIO);
    }

    private void limpiarErrores() {
        txtNombre.setStyle("");
        txtDescripcion.setStyle("");
        txtHorario.setStyle("");
        lblErrorNombre.setText("");
        lblErrorDescripcion.setText("");
        lblErrorHorario.setText("");
    }

    private void limpiarFormulario() {
        limpiarErrores();
        txtNombre.clear();
        txtDescripcion.clear();
        txtHorario.clear();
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
                "No se pudo confirmar la operación. Los cambios fueron revertidos.",
                Alert.AlertType.ERROR);
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
