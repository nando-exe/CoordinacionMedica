/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio.pojo;

import coordinacionmedica.servicio.pojo.enumeraciones.EstadoAsistencia;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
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

    public int getIdAsistencia() {
        return idAsistencia;
    }

    public void setIdAsistencia(int idAsistencia) {
        this.idAsistencia = idAsistencia;
    }

    public int getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(int idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public EstadoAsistencia getEstado() {
        return estado;
    }

    public void setEstado(EstadoAsistencia estado) {
        this.estado = estado;
    }

    public Integer getIdSupervisor() {
        return idSupervisor;
    }

    public void setIdSupervisor(Integer idSupervisor) {
        this.idSupervisor = idSupervisor;
    }
}
