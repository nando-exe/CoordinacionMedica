package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.entidad.IntegrantePersonal;
import java.sql.SQLException;
import java.util.List;

/**
 * @author yajseel
 */
public interface IPersonalRepositorio {

    public boolean verificarSiExisteCorreo(String correo) throws SQLException;

    public boolean verificarSiExisteNombreUsuario(String nombreUsuario) throws SQLException;

    public void guardarPersonal(IntegrantePersonal personal) throws SQLException;

    public void marcarCredencialesComoEnviadas(int idPersonal) throws SQLException;

    public List<IntegrantePersonal> obtenerPersonalActivo() throws SQLException;

    public IntegrantePersonal obtenerPersonalPorId(int idPersonal) throws SQLException;

    public boolean verificarSiExisteCorreoEnOtroIntegranteActivo(String correo,
            int idPersonal) throws SQLException;

    public int contarEstudiantesActivosAsignados(int idTutor) throws SQLException;

    public void actualizarPersonal(IntegrantePersonal personal) throws SQLException;

    public boolean darDeBajaPersonal(int idPersonal) throws SQLException;
}
