/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio.pojo;

import coordinacionmedica.servicio.pojo.enumeraciones.EstatusAsignacion;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author andre
 */
public class Asignacion {
    private int idAsignacion;
    private int idEstudiante;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;          
    private EstatusAsignacion estatus;
    private List<Horario> horarios = new ArrayList<>();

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

    public int getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(int idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public EstatusAsignacion getEstatus() {
        return estatus;
    }

    public void setEstatus(EstatusAsignacion estatus) {
        this.estatus = estatus;
    }

    public List<Horario> getHorarios() {
        return horarios;
    }

    // Nunca deja la lista en null, para poder recorrerla sin validar
    public void setHorarios(List<Horario> horarios) {
        this.horarios = (horarios != null) ? horarios : new ArrayList<>();
    }
}
