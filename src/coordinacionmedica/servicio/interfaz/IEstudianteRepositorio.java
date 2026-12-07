package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Usuario;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * @author andre
 */
public interface IEstudianteRepositorio {

    /* Sección: consulta, búsqueda y asignación de tutor y área */
    public Optional<Estudiante> obtenerEstudiante(int idEstudiante) throws SQLException;

    public Optional<Estudiante> obtenerEstudiantePorIdPersona(int idPersona) throws SQLException;

    public boolean asignarTutor(int idEstudiante, int idTutor) throws SQLException;

    public List<Estudiante> buscarEstudiantes(String criterio) throws SQLException;

    public boolean asignarArea(int idEstudiante, int idArea) throws SQLException;

    /* Sección: registro de estudiantes */
    // Se registra en una sola transaccion para que si falla un paso no quede
    // un usuario sin su estudiante
    public Estudiante registrarEstudiante(Usuario usuario,
            Estudiante estudiante) throws SQLException;

    public boolean verificarSiExisteMatricula(String matricula) throws SQLException;
}
