package coordinacionmedica.servicio.entidad.enumeracion;

/**
 * @author yajseel
 */
public enum RolPersonal {
    COORDINADORA("Coordinadora"), ADMINISTRATIVO("Administrativo"), TUTOR("Tutor");

    private final String descripcion;

    private RolPersonal(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
