package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.ICursoRepository;
import coordinacionmedica.servicio.pojo.Curso;
import java.sql.SQLException;
import java.util.List;

/**
 * Servicio para las operaciones de cursos (CU-11 y CU-13).
 *
 * @author Mgg12
 */
public class CursoService {

    private final ICursoRepository cursoRepository;

    public CursoService(ICursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    public List<Curso> obtenerCursos() throws SQLException {
        return cursoRepository.consultarCursos();
    }

    public List<Curso> obtenerCursosActivos() throws SQLException {
        return cursoRepository.consultarCursosActivos();
    }

    public List<Curso> buscarCursosPorNombre(String nombre) throws SQLException {
        return cursoRepository.buscarCursosPorNombre(nombre);
    }

    public boolean existeNombreCurso(String nombre, int idCursoActual) throws SQLException {
        return cursoRepository.existeNombreCurso(nombre, idCursoActual);
    }

    public int contarEstudiantesInscritos(int idCurso) throws SQLException {
        return cursoRepository.contarEstudiantesInscritos(idCurso);
    }

    public void actualizarCurso(Curso curso) throws SQLException {
        cursoRepository.actualizarCurso(curso);
    }

    public void darDeBajaCurso(int idCurso) throws SQLException {
        cursoRepository.darDeBajaCurso(idCurso);
    }
}
