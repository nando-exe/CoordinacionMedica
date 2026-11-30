package coordinacionmedica.servicio.excepcion;

import java.sql.SQLException;

/**
 * Falla al confirmar una transaccion. Se distingue de SQLException para poder mostrar
 * el mensaje de EX02 en lugar del de EX01.
 *
 * @author Lily Reyes Javier Yajseel
 */
public class ConfirmacionTransaccionException extends SQLException {

    private static final long serialVersionUID = 1L;

    public ConfirmacionTransaccionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
