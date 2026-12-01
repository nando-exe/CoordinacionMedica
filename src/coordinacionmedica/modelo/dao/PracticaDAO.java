/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IPracticaRepository;
import coordinacionmedica.servicio.pojo.Practica;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Mgg12
 */
public class PracticaDAO implements IPracticaRepository {

    @Override
    public Map<Integer, Practica> consultarPracticasPorArea(int idArea) throws SQLException {
        String consulta = "SELECT AreaEstudiante.idEstudiante, Practicas.idPractica, "
                + "Practicas.idAreaEstudiante, Practicas.calificacion, Practicas.periodo, "
                + "Practicas.fechaRegistro, Practicas.idResponsable FROM Practicas "
                + "INNER JOIN AreaEstudiante "
                + "ON AreaEstudiante.idAreaEstudiante = Practicas.idAreaEstudiante "
                + "WHERE AreaEstudiante.idArea = ? "
                + "ORDER BY Practicas.fechaRegistro ASC, Practicas.idPractica ASC";
        Map<Integer, Practica> practicas = new HashMap<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idArea);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    practicas.put(resultado.getInt("idEstudiante"), construirPractica(resultado));
                }
            }
        }
        return practicas;
    }

    @Override
    public Map<Integer, Integer> consultarIdsAreaEstudiante(int idArea) throws SQLException {
        String consulta = "SELECT idEstudiante, idAreaEstudiante FROM AreaEstudiante "
                + "WHERE idArea = ? "
                + "ORDER BY fechaAsignacion ASC, idAreaEstudiante ASC";
        Map<Integer, Integer> idsAreaEstudiante = new HashMap<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idArea);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    idsAreaEstudiante.put(resultado.getInt("idEstudiante"),
                            resultado.getInt("idAreaEstudiante"));
                }
            }
        }
        return idsAreaEstudiante;
    }

    /* Sección: guardado de calificaciones
       Cada instancia (fila de AreaEstudiante) tiene una sola calificación: si ya existe se
       reemplaza con el nuevo valor, la fecha y el responsable de la modificación; todo se
       guarda en una sola transacción */
    @Override
    public void guardarCalificaciones(List<Practica> practicas) throws SQLException {
        if (practicas == null || practicas.isEmpty()) {
            return;
        }
        String consulta = "INSERT INTO Practicas (idAreaEstudiante, calificacion, periodo, "
                + "fechaRegistro, idResponsable) VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE calificacion = VALUES(calificacion), "
                + "fechaRegistro = VALUES(fechaRegistro), "
                + "idResponsable = VALUES(idResponsable)";
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
                for (Practica practica : practicas) {
                    sentencia.setInt(1, practica.obtenerIdAreaEstudiante());
                    sentencia.setFloat(2, practica.obtenerCalificacion());
                    sentencia.setString(3, practica.obtenerPeriodo());
                    sentencia.setDate(4, Date.valueOf(practica.obtenerFechaRegistro()));
                    sentencia.setInt(5, practica.obtenerIdResponsable());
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

    private Practica construirPractica(ResultSet resultado) throws SQLException {
        Practica practica = new Practica();
        practica.establecerIdPractica(resultado.getInt("idPractica"));
        practica.establecerIdAreaEstudiante(resultado.getInt("idAreaEstudiante"));
        practica.establecerCalificacion(resultado.getFloat("calificacion"));
        practica.establecerPeriodo(resultado.getString("periodo"));
        Date fechaRegistro = resultado.getDate("fechaRegistro");
        if (fechaRegistro != null) {
            practica.establecerFechaRegistro(fechaRegistro.toString());
        }
        practica.establecerIdResponsable(resultado.getInt("idResponsable"));
        return practica;
    }
}
