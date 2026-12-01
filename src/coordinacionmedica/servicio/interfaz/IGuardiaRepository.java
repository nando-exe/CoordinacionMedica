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

    public boolean verificarSiExisteGuardiaActiva(String nombre, String horario)
            throws SQLException;

    public boolean verificarSiExisteOtraGuardiaActiva(String nombre, String horario,
            int idGuardia) throws SQLException;

    public boolean verificarSiGuardiaEstaActiva(int idGuardia) throws SQLException;

    public List<Guardia> obtenerGuardiasActivas() throws SQLException;

    public void guardarGuardia(Guardia guardia) throws SQLException;

    public void actualizarGuardia(Guardia guardia) throws SQLException;

    public void darDeBajaGuardia(int idGuardia) throws SQLException;
}