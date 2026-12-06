package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.EstadisticaResumen;
import java.sql.SQLException;
import java.util.List;

/**
 * Repositorio para consultar estadisticas agregadas (CU-15).
 *
 * @author Mgg12
 */
public interface IEstadisticaRepository {

    public List<EstadisticaResumen> consultarEstadisticasCursos(String periodo, int anioResidencia)
            throws SQLException;

    public List<EstadisticaResumen> consultarEstadisticasAreas(int anioResidencia)
            throws SQLException;

    public List<EstadisticaResumen> consultarEstadisticasHorarios(int anioResidencia)
            throws SQLException;

    public List<EstadisticaResumen> consultarEstadisticasAsistencias(int anioResidencia)
            throws SQLException;
}
