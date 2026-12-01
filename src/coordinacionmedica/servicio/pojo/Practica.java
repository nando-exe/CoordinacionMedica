/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio.pojo;

/**
 *
 * @author Mgg12
 */
public class Practica {

    public static final float CALIFICACION_MINIMA = 0;
    public static final float CALIFICACION_MAXIMA = 10;

    private int idPractica;
    private int idAreaEstudiante;
    private float calificacion;
    private String periodo;
    private String fechaRegistro;
    private int idResponsable;

    public Practica() {
    }

    public Practica(int idPractica, int idAreaEstudiante, float calificacion, String periodo,
            String fechaRegistro, int idResponsable) {
        this.idPractica = idPractica;
        this.idAreaEstudiante = idAreaEstudiante;
        this.calificacion = calificacion;
        this.periodo = periodo;
        this.fechaRegistro = fechaRegistro;
        this.idResponsable = idResponsable;
    }

    public int getIdPractica() {
        return idPractica;
    }

    public void setIdPractica(int idPractica) {
        this.idPractica = idPractica;
    }

    public int getIdAreaEstudiante() {
        return idAreaEstudiante;
    }

    public void setIdAreaEstudiante(int idAreaEstudiante) {
        this.idAreaEstudiante = idAreaEstudiante;
    }

    public float getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(float calificacion) {
        this.calificacion = calificacion;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(String fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public int getIdResponsable() {
        return idResponsable;
    }

    public void setIdResponsable(int idResponsable) {
        this.idResponsable = idResponsable;
    }
}
