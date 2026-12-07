package coordinacionmedica.servicio.entidad.enumeracion;

/**
 * @author yajseel
 */
public enum EstadoValidacionConstancia {
    PENDIENTE_DE_VALIDAR("Pendiente de validar"), VALIDADA("Validada");

    private final String descripcion;

    private EstadoValidacionConstancia(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
