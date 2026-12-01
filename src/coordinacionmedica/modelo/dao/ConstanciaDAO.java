/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IConstanciaRepository;
import coordinacionmedica.servicio.pojo.Constancia;
import coordinacionmedica.servicio.pojo.ConstanciaEstado;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Mgg12
 */
public class ConstanciaDAO implements IConstanciaRepository {

    private static final String CONSULTA_BASE_CONSTANCIA =
            "SELECT Constancias.idConstancia, Constancias.idInscripcion, Constancias.folio, "
            + "Constancias.fechaEmision, Constancias.nombreCurso, Constancias.nombreEstudiante, "
            + "Constancias.periodo, Constancias.estado, Inscripciones.idEstudiante "
            + "FROM Constancias "
            + "INNER JOIN Inscripciones ON Inscripciones.idInscripcion = Constancias.idInscripcion "
            + "WHERE Inscripciones.idCurso = ? AND Inscripciones.idEstudiante IN (";

    @Override
    public List<Integer> consultarIdsEstudiantesConConstancia(int idCurso,
            List<Integer> idsEstudiantes) throws SQLException {
        List<Integer> idsConConstancia = new ArrayList<>();
        if (idsEstudiantes == null || idsEstudiantes.isEmpty()) {
            return idsConConstancia;
        }
        String consulta = CONSULTA_BASE_CONSTANCIA + construirMarcadores(idsEstudiantes.size())
                + ")";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            asignarParametros(sentencia, idCurso, idsEstudiantes);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    idsConConstancia.add(resultado.getInt("idEstudiante"));
                }
            }
        }
        return idsConConstancia;
    }

    @Override
    public List<Constancia> consultarConstanciasPorEstudiantes(int idCurso,
            List<Integer> idsEstudiantes) throws SQLException {
        List<Constancia> constancias = new ArrayList<>();
        if (idsEstudiantes == null || idsEstudiantes.isEmpty()) {
            return constancias;
        }
        String consulta = CONSULTA_BASE_CONSTANCIA + construirMarcadores(idsEstudiantes.size())
                + ")";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            asignarParametros(sentencia, idCurso, idsEstudiantes);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    constancias.add(construirConstancia(resultado));
                }
            }
        }
        return constancias;
    }

    /* Sección: registro de constancias
       Se guardan todas en una sola transacción: si alguna falla no se genera ninguna */
    @Override
    public void registrarConstancias(List<Constancia> constancias) throws SQLException {
        if (constancias == null || constancias.isEmpty()) {
            return;
        }
        String consulta = "INSERT INTO Constancias (idInscripcion, folio, fechaEmision, "
                + "nombreCurso, nombreEstudiante, periodo, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
                for (Constancia constancia : constancias) {
                    sentencia.setInt(1, constancia.getIdInscripcion());
                    sentencia.setString(2, constancia.getFolio());
                    sentencia.setDate(3, Date.valueOf(constancia.getFechaEmision()));
                    sentencia.setString(4, constancia.getNombreCurso());
                    sentencia.setString(5, constancia.getNombreEstudiante());
                    sentencia.setString(6, constancia.getPeriodo());
                    sentencia.setString(7, constancia.getEstado().name());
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

    private String construirMarcadores(int cantidad) {
        StringBuilder marcadores = new StringBuilder();
        for (int indice = 0; indice < cantidad; indice++) {
            if (indice > 0) {
                marcadores.append(", ");
            }
            marcadores.append("?");
        }
        return marcadores.toString();
    }

    private void asignarParametros(PreparedStatement sentencia, int idCurso,
            List<Integer> idsEstudiantes) throws SQLException {
        sentencia.setInt(1, idCurso);
        for (int indice = 0; indice < idsEstudiantes.size(); indice++) {
            sentencia.setInt(indice + 2, idsEstudiantes.get(indice));
        }
    }

    private Constancia construirConstancia(ResultSet resultado) throws SQLException {
        Constancia constancia = new Constancia();
        constancia.setIdConstancia(resultado.getInt("idConstancia"));
        constancia.setIdInscripcion(resultado.getInt("idInscripcion"));
        constancia.setFolio(resultado.getString("folio"));
        Date fechaEmision = resultado.getDate("fechaEmision");
        if (fechaEmision != null) {
            constancia.setFechaEmision(fechaEmision.toString());
        }
        constancia.setNombreCurso(resultado.getString("nombreCurso"));
        constancia.setNombreEstudiante(resultado.getString("nombreEstudiante"));
        constancia.setPeriodo(resultado.getString("periodo"));
        String estado = resultado.getString("estado");
        if (estado != null) {
            constancia.setEstado(ConstanciaEstado.valueOf(estado));
        }
        return constancia;
    }
}
