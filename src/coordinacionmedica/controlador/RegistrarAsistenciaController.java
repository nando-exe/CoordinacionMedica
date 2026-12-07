package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.AsignacionDAO;
import coordinacionmedica.modelo.dao.AsistenciaDAO;
import coordinacionmedica.servicio.AsistenciaServicio;
import coordinacionmedica.servicio.entidad.Asignacion;
import coordinacionmedica.servicio.entidad.Asistencia;
import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Horario;
import coordinacionmedica.servicio.sesion.Sesion;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * @author andre
 */
public class RegistrarAsistenciaController implements Initializable {

    private static final String MENSAJE_ERROR_CONEXION =
            "Error en la conexión de la base de datos al registrar movimiento";
    private static final String MENSAJE_DUPLICADO =
            "Solo puedes hacer un registro de entrada y uno de salida por día";
    private static final String SIN_HORA = "";

    private AsistenciaServicio asistenciaServicio;
    private Estudiante estudiante;
    private Asignacion asignacion;
    private Horario horario;

    @FXML
    private Label lblFecha;
    @FXML
    private Label lblHorario;
    @FXML
    private TableView<Asistencia> tblAsistencias;
    @FXML
    private TableColumn<Asistencia, String> colFecha;
    @FXML
    private TableColumn<Asistencia, String> colEntrada;
    @FXML
    private TableColumn<Asistencia, String> colSalida;
    @FXML
    private TableColumn<Asistencia, String> colEstado;

    /* Sección: inicialización y carga de asistencias */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        asistenciaServicio = new AsistenciaServicio(new AsistenciaDAO(), new AsignacionDAO());
        estudiante = Sesion.obtenerInstancia().obtenerEstudiante();
        configurarColumnas();
        cargarInformacion();
    }

    private void configurarColumnas() {
        colFecha.setCellValueFactory(celda -> new SimpleStringProperty(
                Objects.toString(celda.getValue().obtenerFecha(), SIN_HORA)));
        colEntrada.setCellValueFactory(celda -> new SimpleStringProperty(
                Objects.toString(celda.getValue().obtenerHoraEntrada(), SIN_HORA)));
        colSalida.setCellValueFactory(celda -> new SimpleStringProperty(
                Objects.toString(celda.getValue().obtenerHoraSalida(), SIN_HORA)));
        colEstado.setCellValueFactory(celda -> new SimpleStringProperty(
                Objects.toString(celda.getValue().obtenerEstado(), SIN_HORA)));
    }

    private void cargarInformacion() {
        LocalDate hoy = LocalDate.now();
        lblFecha.setText("Fecha: " + hoy);
        try {
            Optional<Asignacion> asignacionActiva = asistenciaServicio.obtenerAsignacionActiva(
                    estudiante.obtenerIdEstudiante(), hoy);
            if (!asignacionActiva.isPresent()) {
                lblHorario.setText("No tienes un horario asignado");
                return;
            }
            asignacion = asignacionActiva.get();
            Optional<Horario> horarioHoy = asistenciaServicio.obtenerHorarioDelDia(asignacion,
                    hoy);
            if (horarioHoy.isPresent()) {
                horario = horarioHoy.get();
                lblHorario.setText("Horario de hoy: " + horario.obtenerHoraEntrada() + " - " +
                        horario.obtenerHoraSalida());
            } else {
                lblHorario.setText("No tienes horario el día de hoy");
            }
            cargarAsistencias();
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "Error en la conexión de la base de datos",
                    Alert.AlertType.ERROR);
        }
    }

    private void cargarAsistencias() throws SQLException {
        tblAsistencias.setItems(FXCollections.observableArrayList(
                asistenciaServicio.obtenerAsistencias(asignacion.obtenerIdAsignacion())));
    }

    /* Sección: registro de entrada y salida */
    @FXML
    private void registrarEntrada(ActionEvent evento) {
        if (!verificarSiHayHorario()) {
            return;
        }
        try {
            LocalDate hoy = LocalDate.now();
            Optional<Asistencia> registroDeHoy = asistenciaServicio.obtenerAsistencia(
                    asignacion.obtenerIdAsignacion(), hoy);
            /* FA03: ya hay un registro de entrada hoy */
            if (registroDeHoy.isPresent()) {
                Utilidad.generarAlerta("Registro duplicado", MENSAJE_DUPLICADO,
                        Alert.AlertType.WARNING);
                return;
            }
            LocalTime hora = LocalTime.now().withNano(0);
            if (asistenciaServicio.registrarEntrada(estudiante.obtenerIdEstudiante())) {
                informarRegistro("Entrada registrada", hora,
                        asistenciaServicio.verificarSiEntradaEsATiempo(hora, horario));
                cargarAsistencias();
            } else {
                Utilidad.generarAlerta("Error", "No se pudo registrar la entrada",
                        Alert.AlertType.ERROR);
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void registrarSalida(ActionEvent evento) {
        if (!verificarSiHayHorario()) {
            return;
        }
        try {
            LocalTime hora = LocalTime.now().withNano(0);
            Optional<Asistencia> asistencia = asistenciaServicio.obtenerAsistencia(
                    asignacion.obtenerIdAsignacion(), LocalDate.now());
            if (!verificarSiPuedeRegistrarSalida(asistencia, hora)) {
                return;
            }
            if (asistenciaServicio.registrarSalida(estudiante.obtenerIdEstudiante())) {
                informarRegistro("Salida registrada", hora,
                        asistenciaServicio.verificarSiEntradaEsATiempo(
                        asistencia.get().obtenerHoraEntrada(), horario));
                cargarAsistencias();
            } else {
                Utilidad.generarAlerta("Error", "No se pudo registrar la salida",
                        Alert.AlertType.ERROR);
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
        }
    }

    private boolean verificarSiPuedeRegistrarSalida(Optional<Asistencia> asistencia,
            LocalTime hora) {
        /* FA02: salida sin entrada previa */
        if (!asistencia.isPresent()) {
            Utilidad.generarAlerta("Sin entrada", "No se encontró un registro de entrada previo",
                    Alert.AlertType.WARNING);
            return false;
        }
        if (asistencia.get().obtenerHoraSalida() != null) {
            Utilidad.generarAlerta("Registro duplicado", MENSAJE_DUPLICADO,
                    Alert.AlertType.WARNING);
            return false;
        }
        if (!asistenciaServicio.verificarSiEsHoraDeSalida(hora, horario)) {
            Utilidad.generarAlerta("Aún no es hora",
                    "Tu hora de salida es a las " + horario.obtenerHoraSalida(),
                    Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private boolean verificarSiHayHorario() {
        if (horario == null) {
            Utilidad.generarAlerta("Sin horario", "No tienes horario asignado para el día de hoy",
                    Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    /* Sección: avisos al estudiante y cierre */
    // FA01: el registro fuera de horario se guarda, pero queda marcado para revision
    private void informarRegistro(String titulo, LocalTime hora, boolean fueATiempo) {
        String mensaje = "Registro exitoso. Hora registrada: " + hora;
        if (!fueATiempo) {
            mensaje = "Registro fuera de horario, quedará marcado para revisión. " +
                    "Hora registrada: " + hora;
        }
        Utilidad.generarAlerta(titulo, mensaje, Alert.AlertType.INFORMATION);
    }

    @FXML
    private void cerrar(ActionEvent evento) {
        Navegador.cerrarVentana(tblAsistencias);
    }
}
