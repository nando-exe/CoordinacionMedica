package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.GuardiaDAO;
import coordinacionmedica.servicio.GuardiaServicio;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.enumeracion.CampoGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoModificacionGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroGuardia;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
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

    private static final String ESTILO_CAMPO_CON_ERROR = "-fx-border-color: #c62828;";
    private static final String MENSAJE_CAMPO_OBLIGATORIO = "Este campo es obligatorio";
    private static final String MENSAJE_FORMATO_DE_HORA = "Usa el formato HH:mm (ej. 09:00)";
    private static final int LONGITUD_MAXIMA_HORA = 5;
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("H:mm");
    private static final DateTimeFormatter FORMATO_HORA_MOSTRADA =
            DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextArea txtDescripcion;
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
    private TextField txtHoraInicio;
    @FXML
    private TextField txtHoraFin;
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
    private final Map<DiaSemana, CheckBox> casillasPorDia = new EnumMap<>(DiaSemana.class);

    /* Sección: inicialización y modo de edición */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        guardiaServicio = new GuardiaServicio(new GuardiaDAO());
        limitarLongitud(txtNombre, Guardia.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtDescripcion, Guardia.LONGITUD_MAXIMA_DESCRIPCION);
        limitarLongitud(txtHoraInicio, LONGITUD_MAXIMA_HORA);
        limitarLongitud(txtHoraFin, LONGITUD_MAXIMA_HORA);
        casillasPorDia.put(DiaSemana.LUNES, chkLunes);
        casillasPorDia.put(DiaSemana.MARTES, chkMartes);
        casillasPorDia.put(DiaSemana.MIERCOLES, chkMiercoles);
        casillasPorDia.put(DiaSemana.JUEVES, chkJueves);
        casillasPorDia.put(DiaSemana.VIERNES, chkViernes);
        casillasPorDia.put(DiaSemana.SABADO, chkSabado);
        casillasPorDia.put(DiaSemana.DOMINGO, chkDomingo);
    }

    public void inicializarEdicion(Guardia guardia) {
        guardiaOriginal = guardia;
        lblTitulo.setText("Modificar guardia");
        txtNombre.setText(guardia.obtenerNombre());
        txtDescripcion.setText(guardia.obtenerDescripcion());
        for (DiaSemana dia : guardia.obtenerDias()) {
            casillasPorDia.get(dia).setSelected(true);
        }
        txtHoraInicio.setText(guardia.obtenerHoraInicio().format(FORMATO_HORA_MOSTRADA));
        txtHoraFin.setText(guardia.obtenerHoraFin().format(FORMATO_HORA_MOSTRADA));
    }

    /* Sección: acciones de los botones */
    @FXML
    private void guardarGuardia(ActionEvent evento) {
        limpiarErrores();
        if (!validarFormatoDeHoras()) {
            return;
        }
        Guardia guardia = construirGuardiaDesdeFormulario();
        try {
            if (guardiaOriginal == null) {
                procesarResultadoDeRegistro(guardiaServicio.registrarGuardia(guardia), guardia);
            } else {
                procesarResultadoDeModificacion(
                        guardiaServicio.modificarGuardia(guardiaOriginal, guardia), guardia);
            }
        } catch (ConfirmacionTransaccionExcepcion excepcion) {
            informarErrorAlConfirmar();
        } catch (SQLException excepcion) {
            informarErrorDeBaseDeDatos();
        }
    }

    @FXML
    private void cancelarRegistro(ActionEvent evento) {
        // Al editar (FA01 de CU-17) solo se descartan los cambios, sin mensaje
        if (guardiaOriginal == null) {
            limpiarFormulario();
            Utilidad.generarAlerta("Registro de guardia", "Operación cancelada",
                    Alert.AlertType.INFORMATION);
        }
        cerrarVentana();
    }

    /* Sección: resultados del registro y la modificación */
    private void procesarResultadoDeRegistro(ResultadoRegistroGuardia resultado,
            Guardia guardia) throws SQLException {
        switch (resultado) {
            case CAMPOS_INCOMPLETOS:
                resaltarCamposIncompletos(guardia);
                break;
            case HORARIO_INVALIDO:
                marcarRangoDeHorasInvalido();
                break;
            case HORARIO_SIN_CLASES:
                marcarHorarioSinClases(guardia);
                break;
            case GUARDIA_DUPLICADA:
                informarGuardiaDuplicada();
                break;
            case REGISTRADA:
                Utilidad.generarAlerta("Registro de guardia",
                        "Guardia registrada con éxito", Alert.AlertType.INFORMATION);
                cerrarVentana();
                break;
            default:
                break;
        }
    }

    private void procesarResultadoDeModificacion(ResultadoModificacionGuardia resultado,
            Guardia guardia) throws SQLException {
        switch (resultado) {
            case CAMPOS_INCOMPLETOS:
                resaltarCamposIncompletos(guardia);
                break;
            case HORARIO_INVALIDO:
                marcarRangoDeHorasInvalido();
                break;
            case HORARIO_SIN_CLASES:
                marcarHorarioSinClases(guardia);
                break;
            case SIN_CAMBIOS:
                Utilidad.generarAlerta("Modificación de guardia",
                        "No se detectaron cambios para guardar", Alert.AlertType.INFORMATION);
                break;
            case MODIFICADA:
                Utilidad.generarAlerta("Modificación de guardia",
                        "Guardia modificada con éxito", Alert.AlertType.INFORMATION);
                cerrarVentana();
                break;
            default:
                break;
        }
    }

    private void informarGuardiaDuplicada() {
        Utilidad.generarAlerta("Guardia duplicada",
                "Ya existe una guardia con el mismo nombre y horario." +
                "\nCorrige los datos e inténtalo nuevamente.",
                Alert.AlertType.WARNING);
    }

    /* Sección: lectura y validación del formulario */
    private Guardia construirGuardiaDesdeFormulario() {
        Guardia guardia = new Guardia();
        if (guardiaOriginal != null) {
            guardia.establecerIdGuardia(guardiaOriginal.obtenerIdGuardia());
        }
        guardia.establecerNombre(txtNombre.getText());
        guardia.establecerDescripcion(txtDescripcion.getText());
        guardia.establecerDias(obtenerDiasSeleccionados());
        guardia.establecerHoraInicio(convertirHora(txtHoraInicio.getText()));
        guardia.establecerHoraFin(convertirHora(txtHoraFin.getText()));
        return guardia;
    }

    private List<DiaSemana> obtenerDiasSeleccionados() {
        List<DiaSemana> diasSeleccionados = new ArrayList<>();
        for (Map.Entry<DiaSemana, CheckBox> casilla : casillasPorDia.entrySet()) {
            if (casilla.getValue().isSelected()) {
                diasSeleccionados.add(casilla.getKey());
            }
        }
        return diasSeleccionados;
    }

    /* Una hora vacía se deja en null para que el servicio la reporte como campo
       obligatorio; el formato ya se revisó en validarFormatoDeHoras */
    private LocalTime convertirHora(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        return LocalTime.parse(texto.trim(), FORMATO_HORA);
    }

    private boolean validarFormatoDeHoras() {
        boolean inicioEsValido = verificarFormatoDeHora(txtHoraInicio);
        boolean finEsValido = verificarFormatoDeHora(txtHoraFin);
        if (!inicioEsValido || !finEsValido) {
            lblErrorHorario.setText(MENSAJE_FORMATO_DE_HORA);
        }
        return inicioEsValido && finEsValido;
    }

    private boolean verificarFormatoDeHora(TextField campoHora) {
        String texto = campoHora.getText();
        if (texto == null || texto.trim().isEmpty()) {
            return true;
        }
        try {
            LocalTime.parse(texto.trim(), FORMATO_HORA);
            return true;
        } catch (DateTimeParseException excepcion) {
            campoHora.setStyle(ESTILO_CAMPO_CON_ERROR);
            return false;
        }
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
            resaltarHorarioIncompleto(guardia);
        }
    }

    private void resaltarHorarioIncompleto(Guardia guardia) {
        boolean faltaInicio = guardia.obtenerHoraInicio() == null;
        boolean faltaFin = guardia.obtenerHoraFin() == null;
        if (faltaInicio) {
            txtHoraInicio.setStyle(ESTILO_CAMPO_CON_ERROR);
        }
        if (faltaFin) {
            txtHoraFin.setStyle(ESTILO_CAMPO_CON_ERROR);
        }
        boolean soloFaltanDias = !faltaInicio && !faltaFin;
        lblErrorHorario.setText(soloFaltanDias ? "Selecciona al menos un día" :
                MENSAJE_CAMPO_OBLIGATORIO);
    }

    /* Se resalta en el formulario como cualquier dato inválido del campo Horario, porque
       la descripción del caso de uso no contempla un mensaje aparte para este caso */
    private void marcarHorarioSinClases(Guardia guardia) throws SQLException {
        List<String> diasSinClases = new ArrayList<>();
        for (DiaSemana dia : guardiaServicio.obtenerDiasSinClases(guardia)) {
            diasSinClases.add(Guardia.obtenerAbreviaturaDelDia(dia));
        }
        txtHoraInicio.setStyle(ESTILO_CAMPO_CON_ERROR);
        txtHoraFin.setStyle(ESTILO_CAMPO_CON_ERROR);
        lblErrorHorario.setText("No hay clases de estudiantes en ese horario: " +
                String.join(", ", diasSinClases));
    }

    private void marcarRangoDeHorasInvalido() {
        txtHoraInicio.setStyle(ESTILO_CAMPO_CON_ERROR);
        txtHoraFin.setStyle(ESTILO_CAMPO_CON_ERROR);
        lblErrorHorario.setText("La hora de fin debe ser mayor que la de inicio");
    }

    private void marcarCampoConError(TextInputControl campo, Label etiquetaError) {
        campo.setStyle(ESTILO_CAMPO_CON_ERROR);
        etiquetaError.setText(MENSAJE_CAMPO_OBLIGATORIO);
    }

    private void limpiarErrores() {
        txtNombre.setStyle("");
        txtDescripcion.setStyle("");
        txtHoraInicio.setStyle("");
        txtHoraFin.setStyle("");
        lblErrorNombre.setText("");
        lblErrorDescripcion.setText("");
        lblErrorHorario.setText("");
    }

    private void limpiarFormulario() {
        limpiarErrores();
        txtNombre.clear();
        txtDescripcion.clear();
        for (CheckBox casilla : casillasPorDia.values()) {
            casilla.setSelected(false);
        }
        txtHoraInicio.clear();
        txtHoraFin.clear();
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
                "No se pudo confirmar la operación. Los cambios fueron revertidos.",
                Alert.AlertType.ERROR);
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
