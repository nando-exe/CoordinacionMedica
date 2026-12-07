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
import java.util.List;
import java.util.Optional;

/**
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
    public Optional<Asignacion> obtenerAsignacionActiva(int idEstudiante, LocalDate fecha) throws SQLException {
        return asignacionRepository.obtenerAsignacionActiva(idEstudiante, fecha);
    }

  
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

    public List<Asistencia> obtenerAsistencias(int idAsignacion) throws SQLException {
        return asistenciaRepository.obtenerAsistencias(idAsignacion);
    }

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

  
    public boolean esHoraDeSalida(LocalTime hora, Horario horario) {
        return !hora.isBefore(horario.getHoraSalida());
    }

    public boolean esEntradaATiempo(LocalTime horaEntrada, Horario horario) {
        LocalTime limite = horario.getHoraEntrada().plusMinutes(TOLERANCIA_ENTRADA_MINUTOS);
        return !horaEntrada.isAfter(limite);
    }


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

  
    public boolean esModificable(Asistencia asistencia) {
        return asistencia.getEstado() == EstadoAsistencia.INCOMPLETA
                || asistencia.getEstado() == EstadoAsistencia.ANOMALA;
    }

    private LocalTime horaActual() {
        return LocalTime.now().withNano(0);
    }
}
