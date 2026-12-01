package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionException;
import coordinacionmedica.servicio.pojo.IntegrantePersonal;
import java.sql.SQLException;
import java.util.List;

/**
 * Acceso a datos del personal.
 *
 * @author Lily Reyes Javier Yajseel
 */
public interface IGestionPersonalRepository {

    /**
     * Indica si el correo ya pertenece a cualquier cuenta, activa o inactiva, sin distinguir
     * mayusculas de minusculas.
     */
    public boolean verificarSiExisteCorreo(String correo) throws SQLException;

    public boolean verificarSiExisteNombreUsuario(String nombreUsuario) throws SQLException;

    /**
     * Guarda al integrante y su cuenta en una sola transaccion y le asigna su identificador.
     *
     * @throws ConfirmacionTransaccionException si falla la confirmacion; los cambios quedan
     *         revertidos (EX02)
     * @throws SQLException si falla la consulta o la insercion (EX01)
     */
    public void guardarPersonal(IntegrantePersonal personal) throws SQLException;

    /**
     * Registra que las credenciales de la cuenta ya fueron enviadas.
     */
    public void marcarCredencialesComoEnviadas(int idPersonal) throws SQLException;

    /**
     * Devuelve el personal con cuenta activa.
     */
    public List<IntegrantePersonal> obtenerPersonalActivo() throws SQLException;

    /**
     * Devuelve al integrante (activo o no) o null si no existe.
     */
    public IntegrantePersonal obtenerPersonalPorId(int idPersonal) throws SQLException;

    /**
     * Igual que verificarSiExisteCorreo, pero ignora la cuenta con el identificador indicado
     * (la que se esta editando).
     */
    public boolean verificarSiExisteCorreoEnOtraCuenta(String correo, int idPersonal)
            throws SQLException;

    /**
     * Cuenta los estudiantes activos asignados al tutor.
     */
    public int contarEstudiantesActivosAsignados(int idTutor) throws SQLException;

    /**
     * Actualiza nombre, apellidos, correo, rol y especialidad en una sola transaccion.
     *
     * @throws ConfirmacionTransaccionException (EX02)
     * @throws SQLException (EX01)
     */
    public void actualizarPersonal(IntegrantePersonal personal) throws SQLException;

    /**
     * Cambia la cuenta a inactiva (baja logica) en una sola transaccion.
     *
     * @throws ConfirmacionTransaccionException (EX02)
     * @throws SQLException (EX01)
     */
    public void darDeBajaPersonal(int idPersonal) throws SQLException;
}
