/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio.pojo;

/**
 * POJO para representar la calificacion de un estudiante en un curso (CU-14).
 *
 * @author Mgg12
 */
public class Calificacion {

    public static final double CALIFICACION_MINIMA = 0.0;
    public static final double CALIFICACION_MAXIMA = 10.0;

    private int idCalificacion;
    private int idInscripcion;
    private int idEstudiante;
    private String matricula;
    private String nombreEstudiante;
    private int anioResidencia;
    private Double valor;
    private String fechaRegistro;
    private int idResponsable;

    public Calificacion() {
    }

    public Calificacion(int idCalificacion, int idInscripcion, int idEstudiante,
            String matricula, String nombreEstudiante, int anioResidencia,
            Double valor, String fechaRegistro, int idResponsable) {
        this.idCalificacion = idCalificacion;
        this.idInscripcion = idInscripcion;
        this.idEstudiante = idEstudiante;
        this.matricula = matricula;
        this.nombreEstudiante = nombreEstudiante;
        this.anioResidencia = anioResidencia;
        this.valor = valor;
        this.fechaRegistro = fechaRegistro;
        this.idResponsable = idResponsable;
    }

    public int getIdCalificacion() {
        return idCalificacion;
    }

    public void setIdCalificacion(int idCalificacion) {
        this.idCalificacion = idCalificacion;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public void setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getNombreEstudiante() {
        return nombreEstudiante;
    }

    public void setNombreEstudiante(String nombreEstudiante) {
        this.nombreEstudiante = nombreEstudiante;
    }

    public int getAnioResidencia() {
        return anioResidencia;
    }

    public void setAnioResidencia(int anioResidencia) {
        this.anioResidencia = anioResidencia;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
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
