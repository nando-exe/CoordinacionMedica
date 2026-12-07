package coordinacionmedica.servicio.excepcion;

import java.sql.SQLException;

/**
 * @author yajseel
 */
public class ConfirmacionTransaccionExcepcion extends SQLException {

    private static final long serialVersionUID = 1L;

    public ConfirmacionTransaccionExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
