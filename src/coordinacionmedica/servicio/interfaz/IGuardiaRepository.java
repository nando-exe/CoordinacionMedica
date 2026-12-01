package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionException;
import coordinacionmedica.servicio.pojo.Guardia;
import java.sql.SQLException;
import java.util.List;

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
     * Igual que verificarSiExisteGuardiaActiva, pero ignora la guardia con el identificador
     * indicado (la que se esta editando).
     */
    public boolean verificarSiExisteOtraGuardiaActiva(String nombre, String horario,
            int idGuardia) throws SQLException;

    public boolean verificarSiGuardiaEstaActiva(int idGuardia) throws SQLException;

    /**
     * Devuelve el catalogo de guardias activas.
     */
    public List<Guardia> obtenerGuardiasActivas() throws SQLException;

    /**
     * Guarda la guardia en una sola transaccion y le asigna su identificador.
     *
     * @throws ConfirmacionTransaccionException si falla la confirmacion; los cambios quedan
     *         revertidos (EX02)
     * @throws SQLException si falla la consulta o la insercion (EX01)
     */
    public void guardarGuardia(Guardia guardia) throws SQLException;

    /**
     * Actualiza nombre, descripcion y horario de la guardia en una sola transaccion.
     *
     * @throws ConfirmacionTransaccionException (EX02)
     * @throws SQLException (EX01)
     */
    public void actualizarGuardia(Guardia guardia) throws SQLException;

    /**
     * Cambia la guardia a inactiva (baja logica) en una sola transaccion.
     *
     * @throws ConfirmacionTransaccionException (EX02)
     * @throws SQLException (EX01)
     */
    public void darDeBajaGuardia(int idGuardia) throws SQLException;
}
