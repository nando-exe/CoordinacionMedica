package coordinacionmedica.servicio.entidad;

/**
 * @author Mgg12
 */
public class EstadisticaResumen {

    private String categoria;
    private int total;
    private String detalle;

    /* Sección: construcción de la entidad */
    public EstadisticaResumen() {
    }

    public EstadisticaResumen(String categoria, int total, String detalle) {
        this.categoria = categoria;
        this.total = total;
        this.detalle = detalle;
    }

    /* Sección: accesores de los datos */
    public String obtenerCategoria() {
        return categoria;
    }

    public void establecerCategoria(String categoria) {
        this.categoria = categoria;
    }

    public int obtenerTotal() {
        return total;
    }

    public void establecerTotal(int total) {
        this.total = total;
    }

    public String obtenerDetalle() {
        return detalle;
    }

    public void establecerDetalle(String detalle) {
        this.detalle = detalle;
    }
}
