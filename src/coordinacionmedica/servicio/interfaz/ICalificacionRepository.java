package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Calificacion;
import java.sql.SQLException;
import java.util.List;

/**
 * Repositorio para consultar y guardar calificaciones de cursos (CU-14).
 *
 * @author Mgg12
 */
public interface ICalificacionRepository {

    public List<Calificacion> consultarCalificacionesPorCurso(int idCurso, int anioResidencia)
            throws SQLException;

    public void guardarCalificaciones(List<Calificacion> calificaciones) throws SQLException;
}
