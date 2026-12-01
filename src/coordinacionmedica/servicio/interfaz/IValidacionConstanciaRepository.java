package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionException;
import coordinacionmedica.servicio.pojo.ConstanciaRevision;
import java.sql.SQLException;
import java.util.List;

/**
 * Acceso a datos de las constancias para su validacion.
 *
 * @author Lily Reyes Javier Yajseel
 */
public interface IValidacionConstanciaRepository {

    /**
     * Devuelve las constancias en estado PENDIENTE_DE_VALIDAR.
     */
    public List<ConstanciaRevision> obtenerConstanciasPendientes() throws SQLException;

    /**
     * Devuelve la constancia (en cualquier estado) o null si no existe.
     */
    public ConstanciaRevision obtenerConstanciaPorId(int idConstancia) throws SQLException;

    /**
     * Cambia el estado de la constancia a VALIDADA en una sola transaccion y conserva sus
     * demas datos.
     *
     * @throws ConfirmacionTransaccionException si falla la confirmacion; los cambios quedan
     *         revertidos (EX02)
     * @throws SQLException si falla la consulta o la actualizacion (EX01)
     */
    public void validarConstancia(int idConstancia) throws SQLException;
}
