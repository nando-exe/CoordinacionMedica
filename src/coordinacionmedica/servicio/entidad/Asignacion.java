package coordinacionmedica.servicio.entidad;

import coordinacionmedica.servicio.entidad.enumeracion.EstatusAsignacion;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * @author andre
 */
public class Asignacion {
    private int idAsignacion;
    private int idEstudiante;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private EstatusAsignacion estatus;
    private List<Horario> horarios = new ArrayList<>();

    /* Sección: construcción de la entidad */
    public Asignacion() {
    }

    public Asignacion(int idAsignacion, int idEstudiante, LocalDate fechaInicio,
            LocalDate fechaFin, EstatusAsignacion estatus, List<Horario> horarios) {
        this.idAsignacion = idAsignacion;
        this.idEstudiante = idEstudiante;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estatus = estatus;
        this.horarios = (horarios != null) ? horarios : new ArrayList<>();
    }

    /* Sección: accesores de los datos */
    public int obtenerIdAsignacion() {
        return idAsignacion;
    }

    public void establecerIdAsignacion(int idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public int obtenerIdEstudiante() {
        return idEstudiante;
    }

    public void establecerIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public LocalDate obtenerFechaInicio() {
        return fechaInicio;
    }

    public void establecerFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate obtenerFechaFin() {
        return fechaFin;
    }

    public void establecerFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public EstatusAsignacion obtenerEstatus() {
        return estatus;
    }

    public void establecerEstatus(EstatusAsignacion estatus) {
        this.estatus = estatus;
    }

    public List<Horario> obtenerHorarios() {
        return horarios;
    }

    // Nunca deja la lista en null, para poder recorrerla sin validar
    public void establecerHorarios(List<Horario> horarios) {
        this.horarios = (horarios != null) ? horarios : new ArrayList<>();
    }
}
