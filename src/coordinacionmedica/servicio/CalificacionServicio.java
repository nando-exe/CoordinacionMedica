package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.ICalificacionRepositorio;
import coordinacionmedica.servicio.entidad.Calificacion;
import java.sql.SQLException;
import java.util.List;

/**
 * @author Mgg12
 */
public class CalificacionServicio {

    private final ICalificacionRepositorio calificacionRepositorio;

    public CalificacionServicio(ICalificacionRepositorio calificacionRepositorio) {
        this.calificacionRepositorio = calificacionRepositorio;
    }

    /* Sección: consulta, validación y guardado de calificaciones */
    public List<Calificacion> obtenerCalificacionesPorCurso(int idCurso, int anioResidencia)
            throws SQLException {
        return calificacionRepositorio.consultarCalificacionesPorCurso(idCurso, anioResidencia);
    }

    public boolean verificarSiCalificacionEsValida(double valor) {
        return valor >= Calificacion.CALIFICACION_MINIMA &&
                valor <= Calificacion.CALIFICACION_MAXIMA;
    }

    public void guardarCalificaciones(List<Calificacion> calificaciones) throws SQLException {
        calificacionRepositorio.guardarCalificaciones(calificaciones);
    }
}
