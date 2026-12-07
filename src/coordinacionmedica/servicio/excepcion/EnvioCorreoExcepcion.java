package coordinacionmedica.servicio.excepcion;

/**
 * @author yajseel
 */
public class EnvioCorreoExcepcion extends Exception {

    private static final long serialVersionUID = 1L;

    public EnvioCorreoExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
