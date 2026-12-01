package coordinacionmedica.servicio.pojo;

import coordinacionmedica.servicio.pojo.enumeraciones.EstadoValidacionConstancia;

/**
 * Constancia generada en el CU-15 que la Coordinadora revisa y valida en el CU-18.
 *
 * @author Lily Reyes Javier Yajseel
 */
public class ConstanciaRevision {

    private int idConstancia;
    private String folio;
    private String nombreEstudiante;
    private String nombreCurso;
    private String periodo;
    private String fechaEmision;
    private EstadoValidacionConstancia estado;

    public ConstanciaRevision() {
    }

    public ConstanciaRevision(int idConstancia, String folio, String nombreEstudiante,
            String nombreCurso, String periodo, String fechaEmision,
            EstadoValidacionConstancia estado) {
        this.idConstancia = idConstancia;
        this.folio = folio;
        this.nombreEstudiante = nombreEstudiante;
        this.nombreCurso = nombreCurso;
        this.periodo = periodo;
        this.fechaEmision = fechaEmision;
        this.estado = estado;
    }

    public int obtenerIdConstancia() {
        return idConstancia;
    }

    public void establecerIdConstancia(int idConstancia) {
        this.idConstancia = idConstancia;
    }

    public String obtenerFolio() {
        return folio;
    }

    public void establecerFolio(String folio) {
        this.folio = folio;
    }

    public String obtenerNombreEstudiante() {
        return nombreEstudiante;
    }

    public void establecerNombreEstudiante(String nombreEstudiante) {
        this.nombreEstudiante = nombreEstudiante;
    }

    public String obtenerNombreCurso() {
        return nombreCurso;
    }

    public void establecerNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    public String obtenerPeriodo() {
        return periodo;
    }

    public void establecerPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public String obtenerFechaEmision() {
        return fechaEmision;
    }

    public void establecerFechaEmision(String fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public EstadoValidacionConstancia obtenerEstado() {
        return estado;
    }

    public void establecerEstado(EstadoValidacionConstancia estado) {
        this.estado = estado;
    }
}
