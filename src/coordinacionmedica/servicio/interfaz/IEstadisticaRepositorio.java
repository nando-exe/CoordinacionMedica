package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.EstadisticaResumen;
import java.sql.SQLException;
import java.util.List;

/**
 * @author Mgg12
 */
public interface IEstadisticaRepositorio {

    /* Sección: consultas de estadísticas por tipo */
    public List<EstadisticaResumen> consultarEstadisticasCursos(String periodo, int anioResidencia)
            throws SQLException;

    public List<EstadisticaResumen> consultarEstadisticasAreas(int anioResidencia)
            throws SQLException;

    public List<EstadisticaResumen> consultarEstadisticasHorarios(int anioResidencia)
            throws SQLException;

    public List<EstadisticaResumen> consultarEstadisticasAsistencias(int anioResidencia)
            throws SQLException;
}
