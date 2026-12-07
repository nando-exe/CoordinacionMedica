package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.entidad.Guardia;
import java.sql.SQLException;
import java.util.List;

/**
 * @author yajseel
 */
public interface IGuardiaRepositorio {

    /* Sección: validaciones del catálogo de guardias */
    public boolean verificarSiExisteGuardiaActiva(String nombre, String horario)
            throws SQLException;

    // Ignora la guardia que se esta editando para que no choque consigo misma
    public boolean verificarSiExisteOtraGuardiaActiva(String nombre, String horario,
            int idGuardia) throws SQLException;

    public boolean verificarSiGuardiaEstaActiva(int idGuardia) throws SQLException;

    /* Sección: consulta, registro, modificación y baja de guardias */
    public List<Guardia> obtenerGuardiasActivas() throws SQLException;

    public void guardarGuardia(Guardia guardia) throws SQLException;

    public void actualizarGuardia(Guardia guardia) throws SQLException;

    public void darDeBajaGuardia(int idGuardia) throws SQLException;
}
