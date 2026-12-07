package coordinacionmedica.servicio.entidad;

/**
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

    /* Sección: construcción de la entidad */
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

    /* Sección: accesores de los datos */
    public int obtenerIdCalificacion() {
        return idCalificacion;
    }

    public void establecerIdCalificacion(int idCalificacion) {
        this.idCalificacion = idCalificacion;
    }

    public int obtenerIdInscripcion() {
        return idInscripcion;
    }

    public void establecerIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public int obtenerIdEstudiante() {
        return idEstudiante;
    }

    public void establecerIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public String obtenerMatricula() {
        return matricula;
    }

    public void establecerMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String obtenerNombreEstudiante() {
        return nombreEstudiante;
    }

    public void establecerNombreEstudiante(String nombreEstudiante) {
        this.nombreEstudiante = nombreEstudiante;
    }

    public int obtenerAnioResidencia() {
        return anioResidencia;
    }

    public void establecerAnioResidencia(int anioResidencia) {
        this.anioResidencia = anioResidencia;
    }

    public Double obtenerValor() {
        return valor;
    }

    public void establecerValor(Double valor) {
        this.valor = valor;
    }

    public String obtenerFechaRegistro() {
        return fechaRegistro;
    }

    public void establecerFechaRegistro(String fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public int obtenerIdResponsable() {
        return idResponsable;
    }

    public void establecerIdResponsable(int idResponsable) {
        this.idResponsable = idResponsable;
    }
}
