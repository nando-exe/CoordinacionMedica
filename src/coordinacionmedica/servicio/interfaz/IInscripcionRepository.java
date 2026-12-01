/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Inscripcion;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Mgg12
 */
public interface IInscripcionRepository {

    public List<Estudiante> consultarEstudiantesInscritos(int idCurso) throws SQLException;

    public List<Integer> consultarIdsEstudiantesInscritos(int idCurso, String periodo)
            throws SQLException;

    public Map<Integer, Integer> consultarIdsInscripcion(int idCurso) throws SQLException;

    public void registrarInscripciones(List<Inscripcion> inscripciones) throws SQLException;
}
