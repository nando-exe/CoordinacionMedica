package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.AsignacionDAO;
import coordinacionmedica.modelo.dao.AsistenciaDAO;
import coordinacionmedica.servicio.AsistenciaServicio;
import coordinacionmedica.servicio.entidad.Asignacion;
import coordinacionmedica.servicio.entidad.Asistencia;
import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.sesion.Sesion;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

/**
 * @author andre
 */
public class AsistenciaExtemporaneaController implements Initializable {

    private static final String MENSAJE_ERROR = "Error al registrar la asistencia extemporánea";

    private Estudiante estudiante;
    private AsistenciaServicio asistenciaServicio;

    @FXML
    private TextField txtEstudiante;
    @FXML
    private TextField txtMatricula;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private TextField txtHoraEntrada;
    @FXML
    private TextField txtHoraSalida;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        asistenciaServicio = new AsistenciaServicio(new AsistenciaDAO(), new AsignacionDAO());
    }

    public void inicializarInformacion(Estudiante estudiante) {
        this.estudiante = estudiante;
        txtEstudiante.setText(estudiante.obtenerNombre() + " " +
                estudiante.obtenerApellidoPaterno() + " " +
                estudiante.obtenerApellidoMaterno());
        txtMatricula.setText(estudiante.obtenerMatricula());
    }

    /* Sección: acciones de los botones */
    @FXML
    private void guardarAsistencia(ActionEvent evento) {
        if (verificarCamposCompletos()) {
            registrarAsistencia();
        }
    }

    @FXML
    private void cancelarRegistro(ActionEvent evento) {
        Navegador.cerrarVentana(txtEstudiante);
    }

    /* Sección: validación y guardado de la asistencia extemporánea */
    private boolean verificarCamposCompletos() {
        boolean estanCompletos = dpFecha.getValue() != null &&
                !txtHoraEntrada.getText().trim().isEmpty() &&
                !txtHoraSalida.getText().trim().isEmpty();
        if (!estanCompletos) {
            Utilidad.generarAlerta("Campos vacios", "Existen campos vacíos, por favor rellénalos",
                    Alert.AlertType.WARNING);
        }
        return estanCompletos;
    }

    private void registrarAsistencia() {
        try {
            LocalDate fecha = dpFecha.getValue();
            LocalTime horaEntrada = LocalTime.parse(txtHoraEntrada.getText().trim());
            LocalTime horaSalida = LocalTime.parse(txtHoraSalida.getText().trim());
            if (verificarDatos(fecha, horaEntrada, horaSalida)) {
                guardarEnBaseDeDatos(fecha, horaEntrada, horaSalida);
            }
        } catch (DateTimeParseException excepcion) {
            Utilidad.generarAlerta("Formato incorrecto",
                    "Escribe las horas con el formato HH:mm, por ejemplo 09:00",
                    Alert.AlertType.WARNING);
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", MENSAJE_ERROR, Alert.AlertType.ERROR);
        }
    }

    private boolean verificarDatos(LocalDate fecha, LocalTime horaEntrada,
            LocalTime horaSalida) throws SQLException {
        if (!fecha.isBefore(LocalDate.now())) {
            Utilidad.generarAlerta("Fecha invalida", "La fecha debe ser anterior al dia de hoy",
                    Alert.AlertType.WARNING);
            return false;
        }
        if (!horaSalida.isAfter(horaEntrada)) {
            Utilidad.generarAlerta("Horas invalidas",
                    "La hora de salida debe ser posterior a la hora de entrada",
                    Alert.AlertType.WARNING);
            return false;
        }
        Optional<Asignacion> asignacion = asistenciaServicio.obtenerAsignacionActiva(
                estudiante.obtenerIdEstudiante(), fecha);
        if (!asignacion.isPresent() || !asistenciaServicio.obtenerHorarioDelDia(
                asignacion.get(), fecha).isPresent()) {
            Utilidad.generarAlerta("Sin horario",
                    "El estudiante no tiene horario asignado en la fecha seleccionada",
                    Alert.AlertType.WARNING);
            return false;
        }
        /* FA03: ya existe un registro de ese movimiento en la fecha */
        Optional<Asistencia> existente = asistenciaServicio.obtenerAsistencia(
                asignacion.get().obtenerIdAsignacion(), fecha);
        if (existente.isPresent() && !asistenciaServicio.verificarSiEsModificable(
                existente.get())) {
            Utilidad.generarAlerta("Registro duplicado",
                    "El estudiante ya cuenta con un registro de ese movimiento en la fecha " +
                    "seleccionada", Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private void guardarEnBaseDeDatos(LocalDate fecha, LocalTime horaEntrada,
            LocalTime horaSalida) throws SQLException {
        int idSupervisor = Sesion.obtenerInstancia().obtenerPersonal().obtenerIdPersonal();
        Asistencia asistencia = new Asistencia();
        asistencia.establecerFecha(fecha);
        asistencia.establecerHoraEntrada(horaEntrada);
        asistencia.establecerHoraSalida(horaSalida);
        asistencia.establecerIdSupervisor(idSupervisor);
        boolean seRegistro = asistenciaServicio.registrarExtemporanea(
                estudiante.obtenerIdEstudiante(), asistencia);
        if (seRegistro) {
            Utilidad.generarAlerta("Registro exitoso",
                    "Asistencia extemporánea registrada correctamente",
                    Alert.AlertType.INFORMATION);
            Navegador.cerrarVentana(txtEstudiante);
        } else {
            Utilidad.generarAlerta("Error", MENSAJE_ERROR, Alert.AlertType.ERROR);
        }
    }
}
