package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.entidad.IntegrantePersonal;
import java.sql.SQLException;
import java.util.List;

/**
 * @author yajseel
 */
public interface IPersonalRepositorio {

    /* Sección: registro de personal */
    // Se revisan tambien las cuentas inactivas porque la base no permite repetir un correo
    public boolean verificarSiExisteCorreo(String correo) throws SQLException;

    public boolean verificarSiExisteNombreUsuario(String nombreUsuario) throws SQLException;

    public void guardarPersonal(IntegrantePersonal personal) throws SQLException;

    public void marcarCredencialesComoEnviadas(int idPersonal) throws SQLException;

    /* Sección: consulta, modificación y baja de personal */
    public List<IntegrantePersonal> obtenerPersonalActivo() throws SQLException;

    public IntegrantePersonal obtenerPersonalPorId(int idPersonal) throws SQLException;

    // Ignora la cuenta que se esta editando para que no choque consigo misma
    public boolean verificarSiExisteCorreoEnOtroIntegranteActivo(String correo,
            int idPersonal) throws SQLException;

    public int contarEstudiantesActivosAsignados(int idTutor) throws SQLException;

    public void actualizarPersonal(IntegrantePersonal personal) throws SQLException;

    public void darDeBajaPersonal(int idPersonal) throws SQLException;
}
