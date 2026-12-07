package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IEstadisticaRepositorio;
import coordinacionmedica.servicio.entidad.EstadisticaResumen;
import java.sql.SQLException;
import java.util.List;

/**
 * @author Mgg12
 */
public class EstadisticaServicio {

    private final IEstadisticaRepositorio estadisticaRepositorio;

    public EstadisticaServicio(IEstadisticaRepositorio estadisticaRepositorio) {
        this.estadisticaRepositorio = estadisticaRepositorio;
    }

    /* Sección: consulta de estadísticas según el tipo */
    public List<EstadisticaResumen> obtenerEstadisticas(String tipo, String periodo,
            int anioResidencia) throws SQLException {
        if ("Cursos".equals(tipo)) {
            return estadisticaRepositorio.consultarEstadisticasCursos(periodo, anioResidencia);
        }
        if ("Areas".equals(tipo)) {
            return estadisticaRepositorio.consultarEstadisticasAreas(anioResidencia);
        }
        if ("Horarios".equals(tipo)) {
            return estadisticaRepositorio.consultarEstadisticasHorarios(anioResidencia);
        }
        return estadisticaRepositorio.consultarEstadisticasAsistencias(anioResidencia);
    }
}
