package coordinacionmedica.servicio.entidad;

import coordinacionmedica.servicio.entidad.enumeracion.EstadoAsistencia;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @author andre
 */
public class Asistencia {
    private int idAsistencia;
    private int idAsignacion;
    private LocalDate fecha;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;
    private EstadoAsistencia estado;
    private Integer idSupervisor;

    /* Sección: construcción de la entidad */
    public Asistencia() {
    }

    public Asistencia(int idAsistencia, int idAsignacion, LocalDate fecha, LocalTime horaEntrada,
            LocalTime horaSalida, EstadoAsistencia estado, Integer idSupervisor) {
        this.idAsistencia = idAsistencia;
        this.idAsignacion = idAsignacion;
        this.fecha = fecha;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
        this.estado = estado;
        this.idSupervisor = idSupervisor;
    }

    /* Sección: accesores de los datos */
    public int obtenerIdAsistencia() {
        return idAsistencia;
    }

    public void establecerIdAsistencia(int idAsistencia) {
        this.idAsistencia = idAsistencia;
    }

    public int obtenerIdAsignacion() {
        return idAsignacion;
    }

    public void establecerIdAsignacion(int idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public LocalDate obtenerFecha() {
        return fecha;
    }

    public void establecerFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime obtenerHoraEntrada() {
        return horaEntrada;
    }

    public void establecerHoraEntrada(LocalTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalTime obtenerHoraSalida() {
        return horaSalida;
    }

    public void establecerHoraSalida(LocalTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public EstadoAsistencia obtenerEstado() {
        return estado;
    }

    public void establecerEstado(EstadoAsistencia estado) {
        this.estado = estado;
    }

    public Integer obtenerIdSupervisor() {
        return idSupervisor;
    }

    public void establecerIdSupervisor(Integer idSupervisor) {
        this.idSupervisor = idSupervisor;
    }
}
