package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.ICursoRepositorio;
import coordinacionmedica.servicio.entidad.Curso;
import java.sql.SQLException;
import java.util.List;

/**
 * @author Mgg12
 */
public class CursoServicio {

    private final ICursoRepositorio cursoRepositorio;

    public CursoServicio(ICursoRepositorio cursoRepositorio) {
        this.cursoRepositorio = cursoRepositorio;
    }

    /* Sección: consulta de cursos */
    public List<Curso> obtenerCursos() throws SQLException {
        return cursoRepositorio.consultarCursos();
    }

    public List<Curso> obtenerCursosActivos() throws SQLException {
        return cursoRepositorio.consultarCursosActivos();
    }

    public List<Curso> buscarCursosPorNombre(String nombre) throws SQLException {
        return cursoRepositorio.buscarCursosPorNombre(nombre);
    }

    /* Sección: actualización y baja de cursos */
    public boolean verificarSiExisteNombreCurso(String nombre,
            int idCursoActual) throws SQLException {
        return cursoRepositorio.verificarSiExisteNombreCurso(nombre, idCursoActual);
    }

    public int contarEstudiantesInscritos(int idCurso) throws SQLException {
        return cursoRepositorio.contarEstudiantesInscritos(idCurso);
    }

    public void actualizarCurso(Curso curso) throws SQLException {
        cursoRepositorio.actualizarCurso(curso);
    }

    public void darDeBajaCurso(int idCurso) throws SQLException {
        cursoRepositorio.darDeBajaCurso(idCurso);
    }
}
