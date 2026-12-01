package coordinacionmedica.servicio.pojo.enumeraciones;

/**
 * Estado de una constancia dentro del proceso de validacion (CU-15 y CU-18).
 *
 * @author Lily Reyes Javier Yajseel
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
