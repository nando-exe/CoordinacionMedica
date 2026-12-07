package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.Asignacion;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

/**
 * @author andre
 */
public interface IAsignacionRepositorio {

    /* Sección: consulta de la asignación activa */
    public Optional<Asignacion> obtenerAsignacionActiva(int idEstudiante,
            LocalDate fecha) throws SQLException;
}
