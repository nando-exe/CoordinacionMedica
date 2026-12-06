/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Curso;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author Mgg12
 */
public interface ICursoRepository {

    public List<Curso> consultarCursos() throws SQLException;

    public List<Curso> consultarCursosActivos() throws SQLException;

    public List<Curso> buscarCursosPorNombre(String nombre) throws SQLException;

    public boolean existeNombreCurso(String nombre, int idCursoActual) throws SQLException;

    public int contarEstudiantesInscritos(int idCurso) throws SQLException;

    public void actualizarCurso(Curso curso) throws SQLException;

    public void darDeBajaCurso(int idCurso) throws SQLException;
}
