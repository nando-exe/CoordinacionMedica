package coordinacionmedica.servicio.pojo.enumeraciones;

/**
 * Rol que desempena un integrante del personal. Es un atributo del personal, no un actor.
 *
 * @author Lily Reyes Javier Yajseel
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
