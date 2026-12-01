package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Personal;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Repositorio para consultar al integrante del personal durante el inicio de sesion.
 *
 * @author andre
 */
public interface IPersonalSesionRepository {

    public Optional<Personal> obtenerPorIdPersona(int idPersona) throws SQLException;
}
