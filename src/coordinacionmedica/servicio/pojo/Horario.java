/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio.pojo;

import coordinacionmedica.servicio.pojo.enumeraciones.DiaSemana;
import java.time.LocalTime;

/**
 *
 * @author andre
 */
public class Horario {
    private int idHorario;
    private int idAsignacion;
    private DiaSemana diaDeLaSemana;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;

    public Horario() {
    }

    public Horario(int idHorario, int idAsignacion, DiaSemana diaDeLaSemana,
                   LocalTime horaEntrada, LocalTime horaSalida) {
        this.idHorario = idHorario;
        this.idAsignacion = idAsignacion;
        this.diaDeLaSemana = diaDeLaSemana;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
    }

    public int getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(int idHorario) {
        this.idHorario = idHorario;
    }

    public int getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(int idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public DiaSemana getDiaDeLaSemana() {
        return diaDeLaSemana;
    }

    public void setDiaDeLaSemana(DiaSemana diaDeLaSemana) {
        this.diaDeLaSemana = diaDeLaSemana;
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
}
