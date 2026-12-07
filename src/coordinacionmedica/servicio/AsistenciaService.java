/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IAsignacionRepository;
import coordinacionmedica.servicio.interfaz.IAsistenciaRepository;
import coordinacionmedica.servicio.pojo.Asignacion;
import coordinacionmedica.servicio.pojo.Asistencia;
import coordinacionmedica.servicio.pojo.Horario;
import coordinacionmedica.servicio.pojo.enumeraciones.DiaSemana;
import coordinacionmedica.servicio.pojo.enumeraciones.EstadoAsistencia;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

/**
 * Reglas del registro de asistencia. El controlador valida cada caso para mostrar
 * su mensaje; aqui se repiten las mismas reglas como proteccion y se devuelve
 * false si alguna no se cumple.
 *
 * @author andre
 */
public class AsistenciaService {

    public static final int TOLERANCIA_ENTRADA_MINUTOS = 5;

    private final IAsistenciaRepository asistenciaRepository;
    private final IAsignacionRepository asignacionRepository;

    public AsistenciaService(IAsistenciaRepository asistenciaRepository,
                             IAsignacionRepository asignacionRepository) {
        this.asistenciaRepository = asistenciaRepository;
        this.asignacionRepository = asignacionRepository;
    }

    // ------------------------------------------------------------------
    // Consultas para que el controlador valide y muestre el mensaje adecuado
    // ------------------------------------------------------------------

    public Optional<Asignacion> obtenerAsignacionActiva(int idEstudiante, LocalDate fecha) throws SQLException {
        return asignacionRepository.obtenerAsignacionActiva(idEstudiante, fecha);
    }

    /**
     * Busca, dentro de los horarios de la asignacion, el que corresponde al dia
     * de la semana de la fecha indicada.
     */
    public Optional<Horario> obtenerHorarioDelDia(Asignacion asignacion, LocalDate fecha) {
        DiaSemana dia = DiaSemana.desde(fecha.getDayOfWeek());
        for (Horario horario : asignacion.getHorarios()) {
            if (horario.getDiaDeLaSemana() == dia) {
                return Optional.of(horario);
            }
        }
        return Optional.empty();
    }

    public Optional<Asistencia> obtenerAsistencia(int idAsignacion, LocalDate fecha) throws SQLException {
        return asistenciaRepository.obtenerAsistencia(idAsignacion, fecha);
    }

    // ------------------------------------------------------------------
    // Registro de entrada y salida (lo hace el estudiante en el dia actual)
    // ------------------------------------------------------------------

    /**
     * Registra la entrada de hoy con la hora actual. Queda INCOMPLETA hasta que
     * se registre la salida.
     *
     * @return false si no tiene asignacion activa hoy, no tiene horario hoy
     *         o ya registro su entrada
     */
    public boolean registrarEntrada(int idEstudiante) throws SQLException {
        LocalDate hoy = LocalDate.now();
        Optional<Asignacion> asignacion = obtenerAsignacionActiva(idEstudiante, hoy);
        if (!asignacion.isPresent()
                || !obtenerHorarioDelDia(asignacion.get(), hoy).isPresent()) {
            return false;
        }
        int idAsignacion = asignacion.get().getIdAsignacion();
        if (obtenerAsistencia(idAsignacion, hoy).isPresent()) {
            return false;
        }

        Asistencia asistencia = new Asistencia();
        asistencia.setIdAsignacion(idAsignacion);
        asistencia.setFecha(hoy);
        asistencia.setHoraEntrada(horaActual());
        asistencia.setEstado(EstadoAsistencia.INCOMPLETA);
        return asistenciaRepository.registrarEntrada(asistencia);
    }

    /**
     * Registra la salida de hoy con la hora actual y calcula el estado final:
     * NORMAL si la entrada fue dentro de la tolerancia, ANOMALA si no.
     *
     * @return false si no tiene asignacion u horario hoy, no registro entrada,
     *         ya registro su salida o aun no es la hora de salida del horario
     */
    public boolean registrarSalida(int idEstudiante) throws SQLException {
        LocalDate hoy = LocalDate.now();
        LocalTime ahora = horaActual();
        Optional<Asignacion> asignacion = obtenerAsignacionActiva(idEstudiante, hoy);
        if (!asignacion.isPresent()) {
            return false;
        }
        Optional<Horario> horario = obtenerHorarioDelDia(asignacion.get(), hoy);
        if (!horario.isPresent() || !esHoraDeSalida(ahora, horario.get())) {
            return false;
        }
        Optional<Asistencia> asistencia = obtenerAsistencia(asignacion.get().getIdAsignacion(), hoy);
        if (!asistencia.isPresent() || asistencia.get().getHoraSalida() != null) {
            return false;
        }

        EstadoAsistencia estado = esEntradaATiempo(asistencia.get().getHoraEntrada(), horario.get())
                ? EstadoAsistencia.NORMAL
                : EstadoAsistencia.ANOMALA;
        return asistenciaRepository.registrarSalida(asistencia.get().getIdAsistencia(), ahora, estado);
    }

    /** La salida se puede registrar a partir de la hora de salida del horario. */
    public boolean esHoraDeSalida(LocalTime hora, Horario horario) {
        return !hora.isBefore(horario.getHoraSalida());
    }

    /** La entrada es a tiempo si no pasa de la hora de entrada mas la tolerancia. */
    public boolean esEntradaATiempo(LocalTime horaEntrada, Horario horario) {
        LocalTime limite = horario.getHoraEntrada().plusMinutes(TOLERANCIA_ENTRADA_MINUTOS);
        return !horaEntrada.isAfter(limite);
    }

    // ------------------------------------------------------------------
    // Asistencia extemporanea (la registra el personal o la coordinadora)
    // ------------------------------------------------------------------

    /**
     * Registra una asistencia extemporanea aprobada por un supervisor. Si ese dia no
     * hay registro se crea; si hay uno INCOMPLETA o ANOMALA se modifica.
     *
     * @param idSupervisor idPersonal de quien aprueba (se toma de la sesion)
     * @return false si la fecha no es anterior a hoy, la salida no es posterior a la
     *         entrada, no hay asignacion activa o horario ese dia, o la asistencia
     *         existente no es INCOMPLETA ni ANOMALA
     */
    public boolean registrarExtemporanea(int idEstudiante, LocalDate fecha, LocalTime horaEntrada,
            LocalTime horaSalida, int idSupervisor) throws SQLException {
        if (fecha == null || horaEntrada == null || horaSalida == null
                || !fecha.isBefore(LocalDate.now())
                || !horaSalida.isAfter(horaEntrada)) {
            return false;
        }
        Optional<Asignacion> asignacion = obtenerAsignacionActiva(idEstudiante, fecha);
        if (!asignacion.isPresent()
                || !obtenerHorarioDelDia(asignacion.get(), fecha).isPresent()) {
            return false;
        }

        Asistencia extemporanea = new Asistencia();
        extemporanea.setIdAsignacion(asignacion.get().getIdAsignacion());
        extemporanea.setFecha(fecha);
        extemporanea.setHoraEntrada(horaEntrada.withNano(0));
        extemporanea.setHoraSalida(horaSalida.withNano(0));
        extemporanea.setEstado(EstadoAsistencia.EXTEMPORANEA);
        extemporanea.setIdSupervisor(idSupervisor);

        Optional<Asistencia> existente = obtenerAsistencia(extemporanea.getIdAsignacion(), fecha);
        if (!existente.isPresent()) {
            return asistenciaRepository.registrarExtemporanea(extemporanea);
        }
        if (!esModificable(existente.get())) {
            return false;
        }
        return asistenciaRepository.modificarAExtemporanea(extemporanea);
    }

    /** Solo las asistencias INCOMPLETA o ANOMALA pueden volverse extemporaneas. */
    public boolean esModificable(Asistencia asistencia) {
        return asistencia.getEstado() == EstadoAsistencia.INCOMPLETA
                || asistencia.getEstado() == EstadoAsistencia.ANOMALA;
    }

    // La columna TIME no guarda fracciones de segundo
    private LocalTime horaActual() {
        return LocalTime.now().withNano(0);
    }
}
