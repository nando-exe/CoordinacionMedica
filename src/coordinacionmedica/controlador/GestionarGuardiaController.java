package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.GuardiaMemoriaDAO;
import coordinacionmedica.servicio.GuardiaService;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionException;
import coordinacionmedica.servicio.pojo.Guardia;
import coordinacionmedica.servicio.pojo.enumeraciones.CampoGuardia;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoRegistroGuardia;
import coordinacionmedica.utilidades.Utilidades;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.stage.Stage;

/**
 * Controlador de GestionarGuardiaView en su modo de registro (CU-16).
 *
 * @author Lily Reyes Javier Yajseel
 */
public class GestionarGuardiaController implements Initializable {

    private static final String ESTILO_CAMPO_CON_ERROR = "-fx-border-color: #c62828;";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Este campo es obligatorio";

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

    private GuardiaService guardiaService;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        // Al existir la base de datos solo se cambia GuardiaMemoriaDAO por GuardiaDAO
        guardiaService = new GuardiaService(new GuardiaMemoriaDAO());
        limitarLongitud(txtNombre, Guardia.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtDescripcion, Guardia.LONGITUD_MAXIMA_DESCRIPCION);
        limitarLongitud(txtHorario, Guardia.LONGITUD_MAXIMA_HORARIO);
    }

    @FXML
    private void guardarGuardia(ActionEvent evento) {
        limpiarErrores();
        Guardia guardia = construirGuardiaDesdeFormulario();
        ResultadoRegistroGuardia resultado;
        try {
            resultado = guardiaService.registrarGuardia(guardia);
        } catch (ConfirmacionTransaccionException excepcion) {
            informarErrorAlConfirmar();
            return;
        } catch (SQLException excepcion) {
            informarErrorDeBaseDeDatos();
            return;
        }
        procesarResultado(resultado, guardia);
    }

    @FXML
    private void cancelarRegistro(ActionEvent evento) {
        limpiarFormulario();
        Utilidades.generarAlerta("Registro de guardia", "Operación cancelada",
                Alert.AlertType.INFORMATION);
        cerrarVentana();
    }

    private void procesarResultado(ResultadoRegistroGuardia resultado, Guardia guardia) {
        switch (resultado) {
            case CAMPOS_INCOMPLETOS:
                resaltarCamposIncompletos(guardia);
                break;
            case GUARDIA_DUPLICADA:
                Utilidades.generarAlerta("Guardia duplicada",
                        "Ya existe una guardia con el mismo nombre y horario."
                        + "\nCorrige los datos e inténtalo nuevamente.",
                        Alert.AlertType.WARNING);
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

    private Guardia construirGuardiaDesdeFormulario() {
        Guardia guardia = new Guardia();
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
                "Error de base de datos. La guardia no fue registrada.",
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
