package coordinacionmedica.servicio.entidad;

import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import java.time.LocalTime;

/**
 * @author andre
 */
public class Horario {
    private int idHorario;
    private int idAsignacion;
    private DiaSemana diaDeLaSemana;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;

    /* Sección: construcción de la entidad */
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

    /* Sección: accesores de los datos */
    public int obtenerIdHorario() {
        return idHorario;
    }

    public void establecerIdHorario(int idHorario) {
        this.idHorario = idHorario;
    }

    public int obtenerIdAsignacion() {
        return idAsignacion;
    }

    public void establecerIdAsignacion(int idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public DiaSemana obtenerDiaDeLaSemana() {
        return diaDeLaSemana;
    }

    public void establecerDiaDeLaSemana(DiaSemana diaDeLaSemana) {
        this.diaDeLaSemana = diaDeLaSemana;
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
}
