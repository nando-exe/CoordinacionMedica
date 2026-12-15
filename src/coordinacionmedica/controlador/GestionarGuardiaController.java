package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.GuardiaDAO;
import coordinacionmedica.servicio.GuardiaServicio;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.entidad.EstudianteDeGuardia;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.enumeracion.CampoGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoModificacionGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroGuardia;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * @author yajseel
 */
public class GestionarGuardiaController implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(GestionarGuardiaController.class.getName());
    private static final int MINUTOS_ENTRE_HORAS = 30;
    private static final int MINUTOS_POR_DIA = 24 * 60;
    private static final String ESTILO_CAMPO_CON_ERROR = "-fx-border-color: #c62828;";
    private static final String TITULO_ERROR = "Error";
    private static final String TITULO_REGISTRO = "Registro de guardia";
    private static final String TITULO_MODIFICACION = "Modificación de guardia";
    private static final String TITULO_DUPLICADA = "Guardia duplicada";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Este campo es obligatorio";
    private static final String MENSAJE_COMPLETAR_HORARIO =
            "Elige al menos un día y las horas de inicio y fin";
    private static final String MENSAJE_SELECCIONAR_ESTUDIANTE = "Selecciona un estudiante";
    private static final String MENSAJE_RANGO_INVALIDO =
            "La hora de fin debe ser mayor que la de inicio";
    private static final String MENSAJE_ESTUDIANTE_FUERA_DE_HORARIO =
            "El estudiante no tiene horario asignado que cubra la guardia el: ";
    private static final String TEXTO_ELEGIR_HORARIO_PRIMERO =
            "Primero elige los días y el horario";
    private static final String TEXTO_ELEGIR_ESTUDIANTE = "Selecciona un estudiante disponible";
    private static final String TEXTO_SIN_ESTUDIANTES_DISPONIBLES =
            "No hay estudiantes con horario asignado que cubra la guardia";
    private static final String MENSAJE_GUARDIA_REGISTRADA = "Guardia registrada con éxito";
    private static final String MENSAJE_GUARDIA_MODIFICADA = "Guardia modificada con éxito";
    private static final String MENSAJE_SIN_CAMBIOS = "No se detectaron cambios para guardar";
    private static final String MENSAJE_OPERACION_CANCELADA = "Operación cancelada";
    private static final String MENSAJE_GUARDIA_DUPLICADA =
            "Ya existe una guardia con el mismo nombre y horario." +
            "\nCorrige los datos e inténtalo nuevamente.";
    private static final String MENSAJE_ERROR_AL_CONSULTAR_ESTUDIANTES =
            "Error de base de datos. No se pudieron consultar los estudiantes disponibles.";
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
    private HBox pnlDias;
    @FXML
    private CheckBox chkLunes;
    @FXML
    private CheckBox chkMartes;
    @FXML
    private CheckBox chkMiercoles;
    @FXML
    private CheckBox chkJueves;
    @FXML
    private CheckBox chkViernes;
    @FXML
    private CheckBox chkSabado;
    @FXML
    private CheckBox chkDomingo;
    @FXML
    private ComboBox<LocalTime> cmbHoraInicio;
    @FXML
    private ComboBox<LocalTime> cmbHoraFin;
    @FXML
    private ComboBox<EstudianteDeGuardia> cmbEstudiante;
    @FXML
    private Label lblErrorNombre;
    @FXML
    private Label lblErrorDescripcion;
    @FXML
    private Label lblErrorHorario;
    @FXML
    private Label lblErrorEstudiante;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;

    private GuardiaServicio guardiaServicio;
    private Guardia guardiaOriginal;
    private final Map<DiaSemana, CheckBox> casillasDeDias = new EnumMap<>(DiaSemana.class);

    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        guardiaServicio = new GuardiaServicio(new GuardiaDAO());
        limitarLongitud(txtNombre, Guardia.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtDescripcion, Guardia.LONGITUD_MAXIMA_DESCRIPCION);
        relacionarCasillasConDias();
        llenarHoras();
        for (CheckBox casilla : casillasDeDias.values()) {
            casilla.selectedProperty().addListener(
                    (observable, anterior, actual) -> actualizarEstudiantesDisponibles());
        }
        cmbHoraInicio.valueProperty().addListener(
                (observable, anterior, actual) -> actualizarEstudiantesDisponibles());
        cmbHoraFin.valueProperty().addListener(
                (observable, anterior, actual) -> actualizarEstudiantesDisponibles());
    }

    private void relacionarCasillasConDias() {
        casillasDeDias.put(DiaSemana.LUNES, chkLunes);
        casillasDeDias.put(DiaSemana.MARTES, chkMartes);
        casillasDeDias.put(DiaSemana.MIERCOLES, chkMiercoles);
        casillasDeDias.put(DiaSemana.JUEVES, chkJueves);
        casillasDeDias.put(DiaSemana.VIERNES, chkViernes);
        casillasDeDias.put(DiaSemana.SABADO, chkSabado);
        casillasDeDias.put(DiaSemana.DOMINGO, chkDomingo);
    }

    private void llenarHoras() {
        List<LocalTime> horas = new ArrayList<>();
        for (int minutos = 0; minutos < MINUTOS_POR_DIA; minutos += MINUTOS_ENTRE_HORAS) {
            horas.add(LocalTime.MIDNIGHT.plusMinutes(minutos));
        }
        cmbHoraInicio.getItems().setAll(horas);
        cmbHoraFin.getItems().setAll(horas);
    }

    public void inicializarEdicion(Guardia guardia) {
        guardiaOriginal = guardia;
        lblTitulo.setText("Modificar guardia");
        txtNombre.setText(guardia.obtenerNombre());
        txtDescripcion.setText(guardia.obtenerDescripcion());
        for (DiaSemana dia : guardia.obtenerDias()) {
            casillasDeDias.get(dia).setSelected(true);
        }
        seleccionarHora(cmbHoraInicio, guardia.obtenerHoraInicio());
        seleccionarHora(cmbHoraFin, guardia.obtenerHoraFin());
        seleccionarEstudiante(guardia.obtenerEstudiante());
    }

    private void seleccionarHora(ComboBox<LocalTime> listaDeHoras, LocalTime hora) {
        if (!listaDeHoras.getItems().contains(hora)) {
            listaDeHoras.getItems().add(hora);
            listaDeHoras.getItems().sort(null);
        }
        listaDeHoras.setValue(hora);
    }

    private void seleccionarEstudiante(EstudianteDeGuardia estudiante) {
        if (!cmbEstudiante.getItems().contains(estudiante)) {
            cmbEstudiante.getItems().add(0, estudiante);
        }
        cmbEstudiante.setDisable(false);
        cmbEstudiante.setValue(estudiante);
    }

    private void actualizarEstudiantesDisponibles() {
        EstudianteDeGuardia estudianteElegido = cmbEstudiante.getValue();
        List<EstudianteDeGuardia> estudiantes;
        try {
            estudiantes = guardiaServicio.obtenerEstudiantesDisponibles(obtenerDiasElegidos(),
                    cmbHoraInicio.getValue(), cmbHoraFin.getValue());
        } catch (SQLException excepcion) {
            REGISTRADOR.log(Level.SEVERE, MENSAJE_ERROR_AL_CONSULTAR_ESTUDIANTES, excepcion);
            Utilidad.generarAlerta(TITULO_ERROR, MENSAJE_ERROR_AL_CONSULTAR_ESTUDIANTES,
                    Alert.AlertType.ERROR);
            return;
        }
        cmbEstudiante.getItems().setAll(estudiantes);
        cmbEstudiante.setValue(estudiantes.contains(estudianteElegido) ? estudianteElegido : null);
        cmbEstudiante.setDisable(estudiantes.isEmpty());
        cmbEstudiante.setPromptText(obtenerTextoDeAyudaDelEstudiante(estudiantes));
    }

    private String obtenerTextoDeAyudaDelEstudiante(List<EstudianteDeGuardia> estudiantes) {
        boolean horarioCompleto = !obtenerDiasElegidos().isEmpty() &&
                cmbHoraInicio.getValue() != null && cmbHoraFin.getValue() != null;
        if (!horarioCompleto) {
            return TEXTO_ELEGIR_HORARIO_PRIMERO;
        }
        return estudiantes.isEmpty() ? TEXTO_SIN_ESTUDIANTES_DISPONIBLES :
                TEXTO_ELEGIR_ESTUDIANTE;
    }

    private List<DiaSemana> obtenerDiasElegidos() {
        List<DiaSemana> dias = new ArrayList<>();
        for (Map.Entry<DiaSemana, CheckBox> casilla : casillasDeDias.entrySet()) {
            if (casilla.getValue().isSelected()) {
                dias.add(casilla.getKey());
            }
        }
        return dias;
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
            case ESTUDIANTE_FUERA_DE_HORARIO:
                marcarEstudianteFueraDeHorario(guardia);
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
            case ESTUDIANTE_FUERA_DE_HORARIO:
                marcarEstudianteFueraDeHorario(guardia);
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
        guardia.establecerDias(obtenerDiasElegidos());
        guardia.establecerHoraInicio(cmbHoraInicio.getValue());
        guardia.establecerHoraFin(cmbHoraFin.getValue());
        guardia.establecerEstudiante(cmbEstudiante.getValue());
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
            marcarHorarioConError(MENSAJE_COMPLETAR_HORARIO);
        }
        if (camposIncompletos.contains(CampoGuardia.ESTUDIANTE)) {
            marcarEstudianteConError(MENSAJE_SELECCIONAR_ESTUDIANTE);
        }
    }

    private void marcarEstudianteFueraDeHorario(Guardia guardia) {
        List<DiaSemana> dias;
        try {
            dias = guardiaServicio.obtenerDiasFueraDelHorarioDelEstudiante(guardia);
        } catch (SQLException excepcion) {
            informarErrorYCerrar(MENSAJE_ERROR_DE_BASE_DE_DATOS, excepcion);
            return;
        }
        List<String> diasFueraDeHorario = new ArrayList<>();
        for (DiaSemana dia : dias) {
            diasFueraDeHorario.add(Guardia.obtenerAbreviaturaDelDia(dia));
        }
        marcarEstudianteConError(MENSAJE_ESTUDIANTE_FUERA_DE_HORARIO +
                String.join(", ", diasFueraDeHorario));
    }

    private void marcarHorarioConError(String mensaje) {
        pnlDias.setStyle(ESTILO_CAMPO_CON_ERROR);
        cmbHoraInicio.setStyle(ESTILO_CAMPO_CON_ERROR);
        cmbHoraFin.setStyle(ESTILO_CAMPO_CON_ERROR);
        lblErrorHorario.setText(mensaje);
    }

    private void marcarEstudianteConError(String mensaje) {
        cmbEstudiante.setStyle(ESTILO_CAMPO_CON_ERROR);
        lblErrorEstudiante.setText(mensaje);
    }

    private void marcarCampoConError(TextInputControl campo, Label etiquetaError) {
        campo.setStyle(ESTILO_CAMPO_CON_ERROR);
        etiquetaError.setText(MENSAJE_CAMPO_OBLIGATORIO);
    }

    private void limpiarErrores() {
        txtNombre.setStyle("");
        txtDescripcion.setStyle("");
        pnlDias.setStyle("");
        cmbHoraInicio.setStyle("");
        cmbHoraFin.setStyle("");
        cmbEstudiante.setStyle("");
        lblErrorNombre.setText("");
        lblErrorDescripcion.setText("");
        lblErrorHorario.setText("");
        lblErrorEstudiante.setText("");
    }

    private void limpiarFormulario() {
        limpiarErrores();
        txtNombre.clear();
        txtDescripcion.clear();
        for (CheckBox casilla : casillasDeDias.values()) {
            casilla.setSelected(false);
        }
        cmbHoraInicio.setValue(null);
        cmbHoraFin.setValue(null);
        cmbEstudiante.setValue(null);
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
