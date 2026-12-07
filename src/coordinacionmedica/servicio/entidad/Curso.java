package coordinacionmedica.servicio.entidad;

/**
 * @author Mgg12
 */
public class Curso {

    private int idCurso;
    private String nombre;
    private String descripcion;
    private String horario;
    private boolean estaActivo;

    /* Sección: construcción de la entidad */
    public Curso() {
    }

    public Curso(int idCurso, String nombre, String descripcion, String horario,
            boolean estaActivo) {
        this.idCurso = idCurso;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.horario = horario;
        this.estaActivo = estaActivo;
    }

    /* Sección: accesores de los datos */
    public int obtenerIdCurso() {
        return idCurso;
    }

    public void establecerIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public String obtenerNombre() {
        return nombre;
    }

    public void establecerNombre(String nombre) {
        this.nombre = nombre;
    }

    public String obtenerDescripcion() {
        return descripcion;
    }

    public void establecerDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String obtenerHorario() {
        return horario;
    }

    public void establecerHorario(String horario) {
        this.horario = horario;
    }

    public boolean obtenerEstaActivo() {
        return estaActivo;
    }

    public void establecerEstaActivo(boolean estaActivo) {
        this.estaActivo = estaActivo;
    }

    /* Sección: texto mostrado en las listas desplegables */
    @Override
    public String toString() {
        return nombre;
    }
}
