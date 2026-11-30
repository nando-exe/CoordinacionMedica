package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionException;
import coordinacionmedica.servicio.pojo.Guardia;
import java.sql.SQLException;

/**
 * Acceso a datos de las guardias.
 *
 * @author Lily Reyes Javier Yajseel
 */
public interface IGuardiaRepository {

    /**
     * Indica si ya existe una guardia activa con el mismo nombre y horario, sin distinguir
     * mayusculas de minusculas.
     */
    public boolean verificarSiExisteGuardiaActiva(String nombre, String horario)
            throws SQLException;

    /**
     * Guarda la guardia en una sola transaccion y le asigna su identificador.
     *
     * @throws ConfirmacionTransaccionException si falla la confirmacion; los cambios quedan
     *         revertidos (EX02)
     * @throws SQLException si falla la consulta o la insercion (EX01)
     */
    public void guardarGuardia(Guardia guardia) throws SQLException;
}
