package coordinacionmedica.servicio.excepcion;

/**
 * Falla al enviar un correo (EX03 de CU-19).
 *
 * @author Lily Reyes Javier Yajseel
 */
public class EnvioCorreoException extends Exception {

    private static final long serialVersionUID = 1L;

    public EnvioCorreoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
