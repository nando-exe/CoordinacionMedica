package coordinacionmedica.servicio.entidad;

/**
 * @author yajseel
 */
public class Guardia {

    public static final int LONGITUD_MAXIMA_NOMBRE = 80;
    public static final int LONGITUD_MAXIMA_DESCRIPCION = 255;
    public static final int LONGITUD_MAXIMA_HORARIO = 80;

    private int idGuardia;
    private String nombre;
    private String descripcion;
    private String horario;
    private boolean estaActiva;

    /* Sección: construcción de la entidad */
    public Guardia() {
    }

    public Guardia(int idGuardia, String nombre, String descripcion, String horario,
            boolean estaActiva) {
        this.idGuardia = idGuardia;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.horario = horario;
        this.estaActiva = estaActiva;
    }

    /* Sección: accesores de los datos */
    public int obtenerIdGuardia() {
        return idGuardia;
    }

    public void establecerIdGuardia(int idGuardia) {
        this.idGuardia = idGuardia;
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

    public boolean obtenerEstaActiva() {
        return estaActiva;
    }

    public void establecerEstaActiva(boolean estaActiva) {
        this.estaActiva = estaActiva;
    }
}
