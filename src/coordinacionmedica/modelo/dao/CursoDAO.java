/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.ICursoRepository;
import coordinacionmedica.servicio.pojo.Curso;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Mgg12
 */
public class CursoDAO implements ICursoRepository {

    private static final String CONSULTA_BASE_CURSO =
            "SELECT idCurso, nombre, descripcion, horario, estaActivo FROM Cursos ";

    @Override
    public List<Curso> consultarCursos() throws SQLException {
        String consulta = CONSULTA_BASE_CURSO + "ORDER BY nombre";
        return consultarListaCursos(consulta);
    }

    @Override
    public List<Curso> consultarCursosActivos() throws SQLException {
        String consulta = CONSULTA_BASE_CURSO + "WHERE estaActivo = TRUE ORDER BY nombre";
        return consultarListaCursos(consulta);
    }

    @Override
    public boolean existeNombreCurso(String nombre, int idCursoActual) throws SQLException {
        String consulta = "SELECT COUNT(*) FROM Cursos WHERE nombre = ? AND idCurso <> ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, nombre);
            sentencia.setInt(2, idCursoActual);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
                return false;
            }
        }
    }

    @Override
    public int contarEstudiantesInscritos(int idCurso) throws SQLException {
        String consulta =
                "SELECT COUNT(*) FROM Inscripciones WHERE idCurso = ? AND estaActiva = TRUE";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idCurso);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1);
                }
                return 0;
            }
        }
    }

    @Override
    public void actualizarCurso(Curso curso) throws SQLException {
        String consulta = "UPDATE Cursos SET nombre = ?, descripcion = ?, horario = ?, "
                + "estaActivo = ? WHERE idCurso = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, curso.obtenerNombre());
            sentencia.setString(2, curso.obtenerDescripcion());
            sentencia.setString(3, curso.obtenerHorario());
            sentencia.setBoolean(4, curso.obtenerEstaActivo());
            sentencia.setInt(5, curso.obtenerIdCurso());
            sentencia.executeUpdate();
        }
    }

    private List<Curso> consultarListaCursos(String consulta) throws SQLException {
        List<Curso> cursos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                cursos.add(construirCurso(resultado));
            }
        }
        return cursos;
    }

    private Curso construirCurso(ResultSet resultado) throws SQLException {
        Curso curso = new Curso();
        curso.establecerIdCurso(resultado.getInt("idCurso"));
        curso.establecerNombre(resultado.getString("nombre"));
        curso.establecerDescripcion(resultado.getString("descripcion"));
        curso.establecerHorario(resultado.getString("horario"));
        curso.establecerEstaActivo(resultado.getBoolean("estaActivo"));
        return curso;
    }
}
