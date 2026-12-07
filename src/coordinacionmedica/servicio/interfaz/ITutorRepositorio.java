package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.Tutor;
import java.sql.SQLException;
import java.util.List;

/**
 * @author andre
 */
public interface ITutorRepositorio {
    /* Sección: consulta de tutores */
    public List<Tutor> obtenerTutores() throws SQLException;
}
