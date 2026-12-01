/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IInscripcionRepository;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Inscripcion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Mgg12
 */
public class InscripcionDAO implements IInscripcionRepository {

    @Override
    public List<Estudiante> consultarEstudiantesInscritos(int idCurso) throws SQLException {
        String consulta = EstudianteDAO.SELECT_ESTUDIANTE_COMPLETO
                + "INNER JOIN Inscripciones "
                + "ON Inscripciones.idEstudiante = estudiante.idEstudiante "
                + "WHERE Inscripciones.idCurso = ? AND Inscripciones.estaActiva = TRUE "
                + EstudianteDAO.ORDEN_ESTUDIANTE;
        List<Estudiante> estudiantes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idCurso);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    estudiantes.add(EstudianteDAO.mapearEstudiante(resultado));
                }
            }
        }
        return estudiantes;
    }

    @Override
    public List<Integer> consultarIdsEstudiantesInscritos(int idCurso, String periodo)
            throws SQLException {
        String consulta = "SELECT idEstudiante FROM Inscripciones "
                + "WHERE idCurso = ? AND periodo = ? AND estaActiva = TRUE";
        List<Integer> idsEstudiantes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idCurso);
            sentencia.setString(2, periodo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    idsEstudiantes.add(resultado.getInt("idEstudiante"));
                }
            }
        }
        return idsEstudiantes;
    }

    @Override
    public Map<Integer, Integer> consultarIdsInscripcion(int idCurso) throws SQLException {
        String consulta = "SELECT idEstudiante, idInscripcion FROM Inscripciones "
                + "WHERE idCurso = ? AND estaActiva = TRUE ORDER BY idInscripcion";
        Map<Integer, Integer> idsInscripcion = new HashMap<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idCurso);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    idsInscripcion.put(resultado.getInt("idEstudiante"),
                            resultado.getInt("idInscripcion"));
                }
            }
        }
        return idsInscripcion;
    }

    /* Sección: registro de inscripciones
       Se guardan todas en una sola transacción: si alguna falla no se guarda ninguna */
    @Override
    public void registrarInscripciones(List<Inscripcion> inscripciones) throws SQLException {
        if (inscripciones == null || inscripciones.isEmpty()) {
            return;
        }
        String consulta = "INSERT INTO Inscripciones (idEstudiante, idCurso, periodo, "
                + "estaActiva) VALUES (?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
                for (Inscripcion inscripcion : inscripciones) {
                    sentencia.setInt(1, inscripcion.obtenerIdEstudiante());
                    sentencia.setInt(2, inscripcion.obtenerIdCurso());
                    sentencia.setString(3, inscripcion.obtenerPeriodo());
                    sentencia.setBoolean(4, inscripcion.obtenerEstaActiva());
                    sentencia.addBatch();
                }
                sentencia.executeBatch();
                conexion.commit();
            } catch (SQLException excepcion) {
                conexion.rollback();
                throw excepcion;
            } finally {
                conexion.setAutoCommit(true);
            }
        }
    }
}
