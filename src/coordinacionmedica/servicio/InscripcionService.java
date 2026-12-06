package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IInscripcionRepository;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Inscripcion;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio para asignar cursos a estudiantes (CU-12).
 *
 * @author Mgg12
 */
public class InscripcionService {

    private final IInscripcionRepository inscripcionRepository;

    public InscripcionService(IInscripcionRepository inscripcionRepository) {
        this.inscripcionRepository = inscripcionRepository;
    }

    public List<Estudiante> obtenerEstudiantesInscritos(int idCurso) throws SQLException {
        return inscripcionRepository.consultarEstudiantesInscritos(idCurso);
    }

    public List<Integer> obtenerIdsEstudiantesInscritos(int idCurso, String periodo)
            throws SQLException {
        return inscripcionRepository.consultarIdsEstudiantesInscritos(idCurso, periodo);
    }

    /**
     * Inscribe unicamente a los estudiantes que todavia no estan inscritos en ese curso y periodo.
     * Devuelve la cantidad de estudiantes nuevos que si se inscribieron.
     */
    public int inscribirEstudiantes(int idCurso, String periodo, List<Estudiante> seleccionados)
            throws SQLException {
        List<Integer> yaInscritos = inscripcionRepository.consultarIdsEstudiantesInscritos(
                idCurso, periodo);
        List<Inscripcion> nuevasInscripciones = new ArrayList<>();

        for (Estudiante estudiante : seleccionados) {
            if (!yaInscritos.contains(estudiante.getIdEstudiante())) {
                Inscripcion inscripcion = new Inscripcion();
                inscripcion.setIdEstudiante(estudiante.getIdEstudiante());
                inscripcion.setIdCurso(idCurso);
                inscripcion.setPeriodo(periodo);
                inscripcion.setEstaActiva(true);
                nuevasInscripciones.add(inscripcion);
            }
        }

        if (!nuevasInscripciones.isEmpty()) {
            inscripcionRepository.registrarInscripciones(nuevasInscripciones);
        }
        return nuevasInscripciones.size();
    }
}
