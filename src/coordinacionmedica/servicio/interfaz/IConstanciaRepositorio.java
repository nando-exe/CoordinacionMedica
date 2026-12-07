package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.Constancia;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import java.sql.SQLException;
import java.util.List;

/**
 * @author Mgg12
 */
public interface IConstanciaRepositorio {

    /* Sección: generación de constancias */
    public List<Constancia> consultarConstanciasDelCurso(int idCurso) throws SQLException;

    // Se guardan en una sola transaccion para que si una falla no se guarde ninguna
    public void registrarConstancias(List<Constancia> constancias) throws SQLException;

    /* Sección: validación de constancias */
    public List<Constancia> obtenerConstanciasPendientes() throws SQLException;

    public Constancia obtenerConstanciaPorId(int idConstancia) throws SQLException;

    public void validarConstancia(int idConstancia) throws SQLException;
}
