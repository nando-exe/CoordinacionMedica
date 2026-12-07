package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.ICalificacionRepositorio;
import coordinacionmedica.servicio.entidad.Calificacion;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Mgg12
 */
public class CalificacionDAO implements ICalificacionRepositorio {

    /* Sección: consulta de calificaciones por curso */
    @Override
    public List<Calificacion> consultarCalificacionesPorCurso(int idCurso, int anioResidencia)
            throws SQLException {
        String consulta =
                "SELECT Inscripciones.idInscripcion, Estudiantes.idEstudiante, " +
                "Estudiantes.matricula, Estudiantes.anioResidencia, " +
                "CONCAT_WS(' ', Personas.nombre, Personas.apellidoPaterno, " +
                "Personas.apellidoMaterno) AS nombreCompleto, " +
                "Calificaciones.idCalificacion, Calificaciones.calificacion, " +
                "Calificaciones.fechaRegistro, Calificaciones.idResponsable " +
                "FROM Inscripciones " +
                "INNER JOIN Estudiantes ON Estudiantes.idEstudiante = Inscripciones.idEstudiante " +
                "INNER JOIN Personas ON Personas.idPersona = Estudiantes.idPersona " +
                "LEFT JOIN Calificaciones ON Calificaciones.idInscripcion = " +
                "Inscripciones.idInscripcion " +
                "WHERE Inscripciones.idCurso = ? AND Inscripciones.estaActiva = TRUE ";
        if (anioResidencia > 0) {
            consulta += "AND Estudiantes.anioResidencia = ? ";
        }
        consulta += "ORDER BY Personas.apellidoPaterno, Personas.apellidoMaterno, Personas.nombre";

        List<Calificacion> listaCalificaciones = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idCurso);
            if (anioResidencia > 0) {
                sentencia.setInt(2, anioResidencia);
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    listaCalificaciones.add(construirCalificacion(resultado));
                }
            }
        }
        return listaCalificaciones;
    }

    /* Sección: guardado de calificaciones */
    @Override
    public void guardarCalificaciones(List<Calificacion> calificaciones) throws SQLException {
        if (calificaciones == null || calificaciones.isEmpty()) {
            return;
        }
        String consulta =
                "INSERT INTO Calificaciones (idInscripcion, calificacion, fechaRegistro, " +
                "idResponsable) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE calificacion = VALUES(calificacion), " +
                "fechaRegistro = VALUES(fechaRegistro), idResponsable = VALUES(idResponsable)";

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
                for (Calificacion calificacion : calificaciones) {
                    sentencia.setInt(1, calificacion.obtenerIdInscripcion());
                    sentencia.setDouble(2, calificacion.obtenerValor());
                    sentencia.setDate(3, Date.valueOf(calificacion.obtenerFechaRegistro()));
                    sentencia.setInt(4, calificacion.obtenerIdResponsable());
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

    /* Sección: conversión de cada fila del resultado a su entidad */
    private Calificacion construirCalificacion(ResultSet resultado) throws SQLException {
        Calificacion calificacion = new Calificacion();
        calificacion.establecerIdInscripcion(resultado.getInt("idInscripcion"));
        calificacion.establecerIdEstudiante(resultado.getInt("idEstudiante"));
        calificacion.establecerMatricula(resultado.getString("matricula"));
        calificacion.establecerNombreEstudiante(resultado.getString("nombreCompleto"));
        calificacion.establecerAnioResidencia(resultado.getInt("anioResidencia"));
        calificacion.establecerIdCalificacion(resultado.getInt("idCalificacion"));

        double valor = resultado.getDouble("calificacion");
        if (!resultado.wasNull()) {
            calificacion.establecerValor(valor);
        }
        Date fecha = resultado.getDate("fechaRegistro");
        if (fecha != null) {
            calificacion.establecerFechaRegistro(fecha.toString());
        }
        calificacion.establecerIdResponsable(resultado.getInt("idResponsable"));
        return calificacion;
    }
}
