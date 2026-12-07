package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.Curso;
import java.sql.SQLException;
import java.util.List;

/**
 * @author Mgg12
 */
public interface ICursoRepositorio {

    /* Sección: consulta de cursos */
    public List<Curso> consultarCursos() throws SQLException;

    public List<Curso> consultarCursosActivos() throws SQLException;

    public List<Curso> buscarCursosPorNombre(String nombre) throws SQLException;

    /* Sección: actualización y baja de cursos */
    public boolean verificarSiExisteNombreCurso(String nombre,
            int idCursoActual) throws SQLException;

    public int contarEstudiantesInscritos(int idCurso) throws SQLException;

    public void actualizarCurso(Curso curso) throws SQLException;

    public void darDeBajaCurso(int idCurso) throws SQLException;
}
