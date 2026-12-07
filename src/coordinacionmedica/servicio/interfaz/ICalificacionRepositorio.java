package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.Calificacion;
import java.sql.SQLException;
import java.util.List;

/**
 * @author Mgg12
 */
public interface ICalificacionRepositorio {

    /* Sección: consulta y guardado de calificaciones */
    public List<Calificacion> consultarCalificacionesPorCurso(int idCurso, int anioResidencia)
            throws SQLException;

    public void guardarCalificaciones(List<Calificacion> calificaciones) throws SQLException;
}
