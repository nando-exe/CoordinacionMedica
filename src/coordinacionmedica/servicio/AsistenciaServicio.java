package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.Asignacion;
import coordinacionmedica.servicio.entidad.Asistencia;
import coordinacionmedica.servicio.entidad.Horario;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import coordinacionmedica.servicio.entidad.enumeracion.EstadoAsistencia;
import coordinacionmedica.servicio.interfaz.IAsignacionRepositorio;
import coordinacionmedica.servicio.interfaz.IAsistenciaRepositorio;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * @author andre
 */
public class AsistenciaServicio {

    public static final int TOLERANCIA_ENTRADA_MINUTOS = 5;

    private final IAsistenciaRepositorio asistenciaRepositorio;
    private final IAsignacionRepositorio asignacionRepositorio;

    public AsistenciaServicio(IAsistenciaRepositorio asistenciaRepositorio,
            IAsignacionRepositorio asignacionRepositorio) {
        this.asistenciaRepositorio = asistenciaRepositorio;
        this.asignacionRepositorio = asignacionRepositorio;
    }

    /* Sección: consulta de asignación, horario y asistencias */
    public Optional<Asignacion> obtenerAsignacionActiva(int idEstudiante, LocalDate fecha)
            throws SQLException {
        return asignacionRepositorio.obtenerAsignacionActiva(idEstudiante, fecha);
    }

    public Optional<Horario> obtenerHorarioDelDia(Asignacion asignacion, LocalDate fecha) {
        DiaSemana dia = DiaSemana.convertirDesde(fecha.getDayOfWeek());
        for (Horario horario : asignacion.obtenerHorarios()) {
            if (horario.obtenerDiaDeLaSemana() == dia) {
                return Optional.of(horario);
            }
        }
        return Optional.empty();
    }

    public Optional<Asistencia> obtenerAsistencia(int idAsignacion, LocalDate fecha)
            throws SQLException {
        return asistenciaRepositorio.obtenerAsistencia(idAsignacion, fecha);
    }

    public List<Asistencia> obtenerAsistencias(int idAsignacion) throws SQLException {
        return asistenciaRepositorio.obtenerAsistencias(idAsignacion);
    }

    /* Sección: registro de entrada y salida */
    public boolean registrarEntrada(int idEstudiante) throws SQLException {
        LocalDate hoy = LocalDate.now();
        Optional<Asignacion> asignacion = obtenerAsignacionActiva(idEstudiante, hoy);
        if (!asignacion.isPresent() || !obtenerHorarioDelDia(asignacion.get(), hoy).isPresent()) {
            return false;
        }
        int idAsignacion = asignacion.get().obtenerIdAsignacion();
        if (obtenerAsistencia(idAsignacion, hoy).isPresent()) {
            return false;
        }
        Asistencia asistencia = new Asistencia();
        asistencia.establecerIdAsignacion(idAsignacion);
        asistencia.establecerFecha(hoy);
        asistencia.establecerHoraEntrada(obtenerHoraActual());
        asistencia.establecerEstado(EstadoAsistencia.INCOMPLETA);
        return asistenciaRepositorio.registrarEntrada(asistencia);
    }

    public boolean registrarSalida(int idEstudiante) throws SQLException {
        LocalDate hoy = LocalDate.now();
        LocalTime ahora = obtenerHoraActual();
        Optional<Asignacion> asignacion = obtenerAsignacionActiva(idEstudiante, hoy);
        if (!asignacion.isPresent()) {
            return false;
        }
        Optional<Horario> horario = obtenerHorarioDelDia(asignacion.get(), hoy);
        if (!horario.isPresent() || !verificarSiEsHoraDeSalida(ahora, horario.get())) {
            return false;
        }
        Optional<Asistencia> asistencia = obtenerAsistencia(
                asignacion.get().obtenerIdAsignacion(), hoy);
        if (!asistencia.isPresent() || asistencia.get().obtenerHoraSalida() != null) {
            return false;
        }
        boolean llegoATiempo = verificarSiEntradaEsATiempo(
                asistencia.get().obtenerHoraEntrada(), horario.get());
        EstadoAsistencia estado = llegoATiempo ? EstadoAsistencia.NORMAL :
                EstadoAsistencia.ANOMALA;
        return asistenciaRepositorio.registrarSalida(asistencia.get().obtenerIdAsistencia(),
                ahora, estado);
    }

    /* Sección: reglas del horario */
    public boolean verificarSiEsHoraDeSalida(LocalTime hora, Horario horario) {
        return !hora.isBefore(horario.obtenerHoraSalida());
    }

    public boolean verificarSiEntradaEsATiempo(LocalTime horaEntrada, Horario horario) {
        LocalTime limite = horario.obtenerHoraEntrada().plusMinutes(TOLERANCIA_ENTRADA_MINUTOS);
        return !horaEntrada.isAfter(limite);
    }

    /* Sección: asistencia extemporánea */
    public boolean registrarExtemporanea(int idEstudiante, Asistencia datos)
            throws SQLException {
        LocalDate fecha = datos.obtenerFecha();
        LocalTime horaEntrada = datos.obtenerHoraEntrada();
        LocalTime horaSalida = datos.obtenerHoraSalida();
        if (fecha == null || horaEntrada == null || horaSalida == null ||
                !fecha.isBefore(LocalDate.now()) || !horaSalida.isAfter(horaEntrada)) {
            return false;
        }
        Optional<Asignacion> asignacion = obtenerAsignacionActiva(idEstudiante, fecha);
        if (!asignacion.isPresent() || !obtenerHorarioDelDia(asignacion.get(), fecha).isPresent()) {
            return false;
        }
        Asistencia extemporanea = new Asistencia();
        extemporanea.establecerIdAsignacion(asignacion.get().obtenerIdAsignacion());
        extemporanea.establecerFecha(fecha);
        extemporanea.establecerHoraEntrada(horaEntrada.withNano(0));
        extemporanea.establecerHoraSalida(horaSalida.withNano(0));
        extemporanea.establecerEstado(EstadoAsistencia.EXTEMPORANEA);
        extemporanea.establecerIdSupervisor(datos.obtenerIdSupervisor());
        // Si ese dia ya hay una asistencia incompleta o anomala se corrige en lugar de duplicarla
        Optional<Asistencia> existente = obtenerAsistencia(
                extemporanea.obtenerIdAsignacion(), fecha);
        if (!existente.isPresent()) {
            return asistenciaRepositorio.registrarExtemporanea(extemporanea);
        }
        if (!verificarSiEsModificable(existente.get())) {
            return false;
        }
        return asistenciaRepositorio.modificarAExtemporanea(extemporanea);
    }

    public boolean verificarSiEsModificable(Asistencia asistencia) {
        return asistencia.obtenerEstado() == EstadoAsistencia.INCOMPLETA ||
                asistencia.obtenerEstado() == EstadoAsistencia.ANOMALA;
    }

    private LocalTime obtenerHoraActual() {
        return LocalTime.now().withNano(0);
    }
}
