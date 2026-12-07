package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Inscripcion;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * @author Mgg12
 */
public interface IInscripcionRepositorio {

    /* Sección: consulta de inscritos */
    public List<Estudiante> consultarEstudiantesInscritos(int idCurso) throws SQLException;

    public List<Integer> consultarIdsEstudiantesInscritos(int idCurso, String periodo)
            throws SQLException;

    public Map<Integer, Integer> consultarIdsInscripcion(int idCurso) throws SQLException;

    /* Sección: registro de inscripciones */
    public void registrarInscripciones(List<Inscripcion> inscripciones) throws SQLException;
}
