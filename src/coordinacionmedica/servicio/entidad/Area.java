package coordinacionmedica.servicio.entidad;

/**
 * @author Mgg12
 */
public class Area {

    public static final int LONGITUD_MAXIMA_NOMBRE = 100;
    public static final int LONGITUD_MAXIMA_DESCRIPCION = 255;

    private int idArea;
    private String nombre;
    private String descripcion;

    /* Sección: construcción de la entidad */
    public Area() {
    }

    public Area(int idArea, String nombre, String descripcion) {
        this.idArea = idArea;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    /* Sección: accesores de los datos */
    public int obtenerIdArea() {
        return idArea;
    }

    public void establecerIdArea(int idArea) {
        this.idArea = idArea;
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
}
