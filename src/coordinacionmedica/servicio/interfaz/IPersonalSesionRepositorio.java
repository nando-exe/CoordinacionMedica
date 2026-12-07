package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.Personal;
import java.sql.SQLException;
import java.util.Optional;

/**
 * @author andre
 */
public interface IPersonalSesionRepositorio {

    /* Sección: consulta del personal en sesión */
    public Optional<Personal> obtenerPorIdPersona(int idPersona) throws SQLException;
}
