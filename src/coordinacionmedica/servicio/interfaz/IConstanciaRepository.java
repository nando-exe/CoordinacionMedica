/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Constancia;
import java.sql.SQLException;
import java.util.List;

/**
 * Repositorio para el acceso a datos de constancias.
 *
 * @author Mgg12
 */
public interface IConstanciaRepository {

    public List<Integer> consultarIdsEstudiantesConConstancia(int idCurso,
            List<Integer> idsEstudiantes) throws SQLException;

    public List<Constancia> consultarConstanciasPorEstudiantes(int idCurso,
            List<Integer> idsEstudiantes) throws SQLException;

    public void registrarConstancias(List<Constancia> constancias) throws SQLException;
}

