package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.ICalificacionRepository;
import coordinacionmedica.servicio.pojo.Calificacion;
import java.sql.SQLException;
import java.util.List;

/**
 * Servicio para consultar y guardar calificaciones de cursos (CU-14).
 *
 * @author Mgg12
 */
public class CalificacionService {

    private final ICalificacionRepository calificacionRepository;

    public CalificacionService(ICalificacionRepository calificacionRepository) {
        this.calificacionRepository = calificacionRepository;
    }

    public List<Calificacion> obtenerCalificacionesPorCurso(int idCurso, int anioResidencia)
            throws SQLException {
        return calificacionRepository.consultarCalificacionesPorCurso(idCurso, anioResidencia);
    }

    public boolean esCalificacionValida(double valor) {
        return valor >= Calificacion.CALIFICACION_MINIMA
                && valor <= Calificacion.CALIFICACION_MAXIMA;
    }

    public void guardarCalificaciones(List<Calificacion> calificaciones) throws SQLException {
        calificacionRepository.guardarCalificaciones(calificaciones);
    }
}
