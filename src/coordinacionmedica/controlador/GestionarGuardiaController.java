package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.GuardiaDAO;
import coordinacionmedica.servicio.GuardiaServicio;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.entidad.BloqueHorario;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.enumeracion.CampoGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoModificacionGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroGuardia;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.stage.Stage;

/**
 * @author yajseel
 */
public class GestionarGuardiaController implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(GestionarGuardiaController.class.getName());
    private static final String ESTILO_CAMPO_CON_ERROR = "-fx-border-color: #c62828;";
    private static final String TITULO_ERROR = "Error";
    private static final String TITULO_REGISTRO = "Registro de guardia";
    private static final String TITULO_MODIFICACION = "Modificación de guardia";
    private static final String TITULO_DUPLICADA = "Guardia duplicada";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Este campo es obligatorio";
    private static final String MENSAJE_SELECCIONAR_HORARIO = "Selecciona un horario";
    private static final String MENSAJE_RANGO_INVALIDO =
            "La hora de fin debe ser mayor que la de inicio";
    private static final String MENSAJE_SIN_CLASES =
            "No hay clases de estudiantes en ese horario: ";
    private static final String MENSAJE_GUARDIA_REGISTRADA = "Guardia registrada con éxito";
    private static final String MENSAJE_GUARDIA_MODIFICADA = "Guardia modificada con éxito";
    private static final String MENSAJE_SIN_CAMBIOS = "No se detectaron cambios para guardar";
    private static final String MENSAJE_OPERACION_CANCELADA = "Operación cancelada";
    private static final String MENSAJE_GUARDIA_DUPLICADA =
            "Ya existe una guardia con el mismo nombre y horario." +
            "\nCorrige los datos e inténtalo nuevamente.";
    private static final String MENSAJE_ERROR_AL_CONSULTAR_HORARIOS =
            "Error de base de datos. No se pudieron consultar los horarios de clases.";
    private static final String MENSAJE_ERROR_DE_BASE_DE_DATOS =
            "Error de base de datos. La operación no fue realizada.";
    private static final String MENSAJE_ERROR_AL_CONFIRMAR =
            "No se pudo confirmar la operación. Los cambios fueron revertidos.";

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private ComboBox<BloqueHorario> cmbHorario;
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

    private GuardiaServicio guardiaServicio;
    private Guardia guardiaOriginal;

    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        guardiaServicio = new GuardiaServicio(new GuardiaDAO());
        limitarLongitud(txtNombre, Guardia.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtDescripcion, Guardia.LONGITUD_MAXIMA_DESCRIPCION);
        cargarBloquesDeClases();
    }

    private void cargarBloquesDeClases() {
        List<BloqueHorario> bloquesDeClases;
        try {
            bloquesDeClases = guardiaServicio.obtenerBloquesDeClases();
        } catch (SQLException excepcion) {
            REGISTRADOR.log(Level.SEVERE, MENSAJE_ERROR_AL_CONSULTAR_HORARIOS, excepcion);
            Utilidad.generarAlerta(TITULO_ERROR, MENSAJE_ERROR_AL_CONSULTAR_HORARIOS,
                    Alert.AlertType.ERROR);
            return;
        }
        cmbHorario.getItems().setAll(bloquesDeClases);
    }

    public void inicializarEdicion(Guardia guardia) {
        guardiaOriginal = guardia;
        lblTitulo.setText("Modificar guardia");
        txtNombre.setText(guardia.obtenerNombre());
        txtDescripcion.setText(guardia.obtenerDescripcion());
        cmbHorario.getSelectionModel().select(buscarBloqueDeLaGuardia(guardia));
    }

    private BloqueHorario buscarBloqueDeLaGuardia(Guardia guardia) {
        for (BloqueHorario bloque : cmbHorario.getItems()) {
            if (bloque.verificarSiCoincideCon(guardia)) {
                return bloque;
            }
        }
        BloqueHorario horarioActual = new BloqueHorario(guardia.obtenerDias(),
                guardia.obtenerHoraInicio(), guardia.obtenerHoraFin());
        cmbHorario.getItems().add(0, horarioActual);
        return horarioActual;
    }

    @FXML
    private void guardarGuardia(ActionEvent evento) {
        limpiarErrores();
        Guardia guardia = construirGuardiaDesdeFormulario();
        ResultadoRegistroGuardia resultadoDeRegistro = null;
        ResultadoModificacionGuardia resultadoDeModificacion = null;
        try {
            if (guardiaOriginal == null) {
                resultadoDeRegistro = guardiaServicio.registrarGuardia(guardia);
            } else {
                resultadoDeModificacion =
                        guardiaServicio.modificarGuardia(guardiaOriginal, guardia);
            }
        } catch (ConfirmacionTransaccionExcepcion excepcion) {
            informarErrorYCerrar(MENSAJE_ERROR_AL_CONFIRMAR, excepcion);
            return;
        } catch (SQLException excepcion) {
            informarErrorYCerrar(MENSAJE_ERROR_DE_BASE_DE_DATOS, excepcion);
            return;
        }
        if (resultadoDeRegistro != null) {
            procesarResultadoDeRegistro(resultadoDeRegistro, guardia);
        } else {
            procesarResultadoDeModificacion(resultadoDeModificacion, guardia);
        }
    }

    @FXML
    private void cancelarRegistro(ActionEvent evento) {
        if (guardiaOriginal == null) {
            limpiarFormulario();
            Utilidad.generarAlerta(TITULO_REGISTRO, MENSAJE_OPERACION_CANCELADA,
                    Alert.AlertType.INFORMATION);
        }
        cerrarVentana();
    }

    private void procesarResultadoDeRegistro(ResultadoRegistroGuardia resultado,
            Guardia guardia) {
        switch (resultado) {
            case CAMPOS_INCOMPLETOS:
                resaltarCamposIncompletos(guardia);
                break;
            case HORARIO_INVALIDO:
                marcarHorarioConError(MENSAJE_RANGO_INVALIDO);
                break;
            case HORARIO_SIN_CLASES:
                marcarHorarioSinClases(guardia);
                break;
            case GUARDIA_DUPLICADA:
                Utilidad.generarAlerta(TITULO_DUPLICADA, MENSAJE_GUARDIA_DUPLICADA,
                        Alert.AlertType.WARNING);
                break;
            case REGISTRADA:
                Utilidad.generarAlerta(TITULO_REGISTRO, MENSAJE_GUARDIA_REGISTRADA,
                        Alert.AlertType.INFORMATION);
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
            case HORARIO_INVALIDO:
                marcarHorarioConError(MENSAJE_RANGO_INVALIDO);
                break;
            case HORARIO_SIN_CLASES:
                marcarHorarioSinClases(guardia);
                break;
            case SIN_CAMBIOS:
                Utilidad.generarAlerta(TITULO_MODIFICACION, MENSAJE_SIN_CAMBIOS,
                        Alert.AlertType.INFORMATION);
                break;
            case MODIFICADA:
                Utilidad.generarAlerta(TITULO_MODIFICACION, MENSAJE_GUARDIA_MODIFICADA,
                        Alert.AlertType.INFORMATION);
                cerrarVentana();
                break;
            default:
                break;
        }
    }

    private Guardia construirGuardiaDesdeFormulario() {
        Guardia guardia = new Guardia();
        if (guardiaOriginal != null) {
            guardia.establecerIdGuardia(guardiaOriginal.obtenerIdGuardia());
        }
        guardia.establecerNombre(txtNombre.getText());
        guardia.establecerDescripcion(txtDescripcion.getText());
        BloqueHorario bloque = cmbHorario.getValue();
        if (bloque != null) {
            guardia.establecerDias(bloque.obtenerDias());
            guardia.establecerHoraInicio(bloque.obtenerHoraInicio());
            guardia.establecerHoraFin(bloque.obtenerHoraFin());
        }
        return guardia;
    }

    private void resaltarCamposIncompletos(Guardia guardia) {
        List<CampoGuardia> camposIncompletos = guardiaServicio.obtenerCamposIncompletos(guardia);
        if (camposIncompletos.contains(CampoGuardia.NOMBRE)) {
            marcarCampoConError(txtNombre, lblErrorNombre);
        }
        if (camposIncompletos.contains(CampoGuardia.DESCRIPCION)) {
            marcarCampoConError(txtDescripcion, lblErrorDescripcion);
        }
        if (camposIncompletos.contains(CampoGuardia.HORARIO)) {
            marcarHorarioConError(MENSAJE_SELECCIONAR_HORARIO);
        }
    }

    private void marcarHorarioSinClases(Guardia guardia) {
        List<DiaSemana> dias;
        try {
            dias = guardiaServicio.obtenerDiasSinClases(guardia);
        } catch (SQLException excepcion) {
            informarErrorYCerrar(MENSAJE_ERROR_DE_BASE_DE_DATOS, excepcion);
            return;
        }
        List<String> diasSinClases = new ArrayList<>();
        for (DiaSemana dia : dias) {
            diasSinClases.add(Guardia.obtenerAbreviaturaDelDia(dia));
        }
        marcarHorarioConError(MENSAJE_SIN_CLASES + String.join(", ", diasSinClases));
    }

    private void marcarHorarioConError(String mensaje) {
        cmbHorario.setStyle(ESTILO_CAMPO_CON_ERROR);
        lblErrorHorario.setText(mensaje);
    }

    private void marcarCampoConError(TextInputControl campo, Label etiquetaError) {
        campo.setStyle(ESTILO_CAMPO_CON_ERROR);
        etiquetaError.setText(MENSAJE_CAMPO_OBLIGATORIO);
    }

    private void limpiarErrores() {
        txtNombre.setStyle("");
        txtDescripcion.setStyle("");
        cmbHorario.setStyle("");
        lblErrorNombre.setText("");
        lblErrorDescripcion.setText("");
        lblErrorHorario.setText("");
    }

    private void limpiarFormulario() {
        limpiarErrores();
        txtNombre.clear();
        txtDescripcion.clear();
        cmbHorario.getSelectionModel().clearSelection();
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
