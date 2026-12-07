package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IInscripcionRepositorio;
import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Inscripcion;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Mgg12
 */
public class InscripcionServicio {

    private final IInscripcionRepositorio inscripcionRepositorio;

    public InscripcionServicio(IInscripcionRepositorio inscripcionRepositorio) {
        this.inscripcionRepositorio = inscripcionRepositorio;
    }

    /* Sección: consulta e inscripción de estudiantes */
    public List<Estudiante> obtenerEstudiantesInscritos(int idCurso) throws SQLException {
        return inscripcionRepositorio.consultarEstudiantesInscritos(idCurso);
    }

    public List<Integer> obtenerIdsEstudiantesInscritos(int idCurso, String periodo)
            throws SQLException {
        return inscripcionRepositorio.consultarIdsEstudiantesInscritos(idCurso, periodo);
    }

    public int inscribirEstudiantes(int idCurso, String periodo, List<Estudiante> seleccionados)
            throws SQLException {
        List<Integer> yaInscritos = inscripcionRepositorio.consultarIdsEstudiantesInscritos(
                idCurso, periodo);
        List<Inscripcion> nuevasInscripciones = new ArrayList<>();

        for (Estudiante estudiante : seleccionados) {
            if (!yaInscritos.contains(estudiante.obtenerIdEstudiante())) {
                Inscripcion inscripcion = new Inscripcion();
                inscripcion.establecerIdEstudiante(estudiante.obtenerIdEstudiante());
                inscripcion.establecerIdCurso(idCurso);
                inscripcion.establecerPeriodo(periodo);
                inscripcion.establecerEstaActiva(true);
                nuevasInscripciones.add(inscripcion);
            }
        }

        if (!nuevasInscripciones.isEmpty()) {
            inscripcionRepositorio.registrarInscripciones(nuevasInscripciones);
        }
        return nuevasInscripciones.size();
    }
}
