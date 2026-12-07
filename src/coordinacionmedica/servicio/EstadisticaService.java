package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IEstadisticaRepository;
import coordinacionmedica.servicio.pojo.EstadisticaResumen;
import java.sql.SQLException;
import java.util.List;

/**
 * Servicio para obtener estadisticas de cursos, areas, horarios y asistencias (CU-15).
 *
 * @author Mgg12
 */
public class EstadisticaService {

    private final IEstadisticaRepository estadisticaRepository;

    public EstadisticaService(IEstadisticaRepository estadisticaRepository) {
        this.estadisticaRepository = estadisticaRepository;
    }

    public List<EstadisticaResumen> obtenerEstadisticas(String tipo, String periodo,
            int anioResidencia) throws SQLException {
        if ("Cursos".equals(tipo)) {
            return estadisticaRepository.consultarEstadisticasCursos(periodo, anioResidencia);
        }
        if ("Areas".equals(tipo)) {
            return estadisticaRepository.consultarEstadisticasAreas(anioResidencia);
        }
        if ("Horarios".equals(tipo)) {
            return estadisticaRepository.consultarEstadisticasHorarios(anioResidencia);
        }
        return estadisticaRepository.consultarEstadisticasAsistencias(anioResidencia);
    }
}
