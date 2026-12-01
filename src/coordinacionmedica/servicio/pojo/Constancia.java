/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio.pojo;

/**
 *
 * @author Mgg12
 */
public class Constancia {

    private int idConstancia;
    private int idInscripcion;
    private String folio;
    private String fechaEmision;
    private String nombreCurso;
    private String nombreEstudiante;
    private String periodo;
    private ConstanciaEstado estado;

    public Constancia() {
    }

    public Constancia(int idConstancia, int idInscripcion, String folio, String fechaEmision,
            String nombreCurso, String nombreEstudiante, String periodo, ConstanciaEstado estado) {
        this.idConstancia = idConstancia;
        this.idInscripcion = idInscripcion;
        this.folio = folio;
        this.fechaEmision = fechaEmision;
        this.nombreCurso = nombreCurso;
        this.nombreEstudiante = nombreEstudiante;
        this.periodo = periodo;
        this.estado = estado;
    }

    public int getIdConstancia() {
        return idConstancia;
    }

    public void setIdConstancia(int idConstancia) {
        this.idConstancia = idConstancia;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public void setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public String getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(String fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public String getNombreCurso() {
        return nombreCurso;
    }

    public void setNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    public String getNombreEstudiante() {
        return nombreEstudiante;
    }

    public void setNombreEstudiante(String nombreEstudiante) {
        this.nombreEstudiante = nombreEstudiante;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public ConstanciaEstado getEstado() {
        return estado;
    }

    public void setEstado(ConstanciaEstado estado) {
        this.estado = estado;
    }
}
