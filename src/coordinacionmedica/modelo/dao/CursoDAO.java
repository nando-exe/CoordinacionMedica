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
    public List<Curso> buscarCursosPorNombre(String nombre) throws SQLException {
        String consulta = CONSULTA_BASE_CURSO + "WHERE nombre LIKE ? ORDER BY nombre";
        List<Curso> cursos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, "%" + (nombre != null ? nombre.trim() : "") + "%");
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    cursos.add(construirCurso(resultado));
                }
            }
        }
        return cursos;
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
            sentencia.setString(1, curso.getNombre());
            sentencia.setString(2, curso.getDescripcion());
            sentencia.setString(3, curso.getHorario());
            sentencia.setBoolean(4, curso.isEstaActivo());
            sentencia.setInt(5, curso.getIdCurso());
            sentencia.executeUpdate();
        }
    }

    @Override
    public void darDeBajaCurso(int idCurso) throws SQLException {
        String consulta = "UPDATE Cursos SET estaActivo = FALSE WHERE idCurso = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idCurso);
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
        curso.setIdCurso(resultado.getInt("idCurso"));
        curso.setNombre(resultado.getString("nombre"));
        curso.setDescripcion(resultado.getString("descripcion"));
        curso.setHorario(resultado.getString("horario"));
        curso.setEstaActivo(resultado.getBoolean("estaActivo"));
        return curso;
    }
}
