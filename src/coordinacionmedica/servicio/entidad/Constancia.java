package coordinacionmedica.servicio.entidad;

import coordinacionmedica.servicio.entidad.enumeracion.EstadoValidacionConstancia;

/**
 * @author Mgg12
 */
public class Constancia {

    private int idConstancia;
    private int idInscripcion;
    private String folio;
    private String fechaEmision;
    private String nombreEstudiante;
    private String matricula;
    private String nombreCurso;
    private String horarioCurso;
    private String periodo;
    private EstadoValidacionConstancia estado;

    /* Sección: construcción de la entidad */
    public Constancia() {
    }

    /* Sección: estado de la constancia */
    public boolean verificarSiFueGenerada() {
        return idConstancia > 0;
    }

    public boolean verificarSiEstaValidada() {
        return estado == EstadoValidacionConstancia.VALIDADA;
    }

    /* Sección: accesores de los datos */
    public int obtenerIdConstancia() {
        return idConstancia;
    }

    public void establecerIdConstancia(int idConstancia) {
        this.idConstancia = idConstancia;
    }

    public int obtenerIdInscripcion() {
        return idInscripcion;
    }

    public void establecerIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public String obtenerFolio() {
        return folio;
    }

    public void establecerFolio(String folio) {
        this.folio = folio;
    }

    public String obtenerFechaEmision() {
        return fechaEmision;
    }

    public void establecerFechaEmision(String fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public String obtenerNombreEstudiante() {
        return nombreEstudiante;
    }

    public void establecerNombreEstudiante(String nombreEstudiante) {
        this.nombreEstudiante = nombreEstudiante;
    }

    public String obtenerMatricula() {
        return matricula;
    }

    public void establecerMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String obtenerNombreCurso() {
        return nombreCurso;
    }

    public void establecerNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    public String obtenerHorarioCurso() {
        return horarioCurso;
    }

    public void establecerHorarioCurso(String horarioCurso) {
        this.horarioCurso = horarioCurso;
    }

    public String obtenerPeriodo() {
        return periodo;
    }

    public void establecerPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public EstadoValidacionConstancia obtenerEstado() {
        return estado;
    }

    public void establecerEstado(EstadoValidacionConstancia estado) {
        this.estado = estado;
    }
}
