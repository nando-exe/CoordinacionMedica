package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.ICalificacionRepository;
import coordinacionmedica.servicio.pojo.Calificacion;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para consultar y registrar calificaciones de estudiantes inscritos en cursos (CU-14).
 *
 * @author Mgg12
 */
public class CalificacionDAO implements ICalificacionRepository {

    @Override
    public List<Calificacion> consultarCalificacionesPorCurso(int idCurso, int anioResidencia)
            throws SQLException {
        String consulta =
                "SELECT Inscripciones.idInscripcion, Estudiantes.idEstudiante, "
                + "Estudiantes.matricula, Estudiantes.anioResidencia, "
                + "CONCAT_WS(' ', Personas.nombre, Personas.apellidoPaterno, "
                + "Personas.apellidoMaterno) AS nombreCompleto, "
                + "Calificaciones.idCalificacion, Calificaciones.calificacion, "
                + "Calificaciones.fechaRegistro, Calificaciones.idResponsable "
                + "FROM Inscripciones "
                + "INNER JOIN Estudiantes ON Estudiantes.idEstudiante = Inscripciones.idEstudiante "
                + "INNER JOIN Personas ON Personas.idPersona = Estudiantes.idPersona "
                + "LEFT JOIN Calificaciones ON Calificaciones.idInscripcion = Inscripciones.idInscripcion "
                + "WHERE Inscripciones.idCurso = ? AND Inscripciones.estaActiva = TRUE ";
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

    @Override
    public void guardarCalificaciones(List<Calificacion> calificaciones) throws SQLException {
        if (calificaciones == null || calificaciones.isEmpty()) {
            return;
        }
        String consulta =
                "INSERT INTO Calificaciones (idInscripcion, calificacion, fechaRegistro, idResponsable) "
                + "VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE calificacion = VALUES(calificacion), "
                + "fechaRegistro = VALUES(fechaRegistro), idResponsable = VALUES(idResponsable)";

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
                for (Calificacion calificacion : calificaciones) {
                    sentencia.setInt(1, calificacion.getIdInscripcion());
                    sentencia.setDouble(2, calificacion.getValor());
                    sentencia.setDate(3, Date.valueOf(calificacion.getFechaRegistro()));
                    sentencia.setInt(4, calificacion.getIdResponsable());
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

    private Calificacion construirCalificacion(ResultSet resultado) throws SQLException {
        Calificacion calificacion = new Calificacion();
        calificacion.setIdInscripcion(resultado.getInt("idInscripcion"));
        calificacion.setIdEstudiante(resultado.getInt("idEstudiante"));
        calificacion.setMatricula(resultado.getString("matricula"));
        calificacion.setNombreEstudiante(resultado.getString("nombreCompleto"));
        calificacion.setAnioResidencia(resultado.getInt("anioResidencia"));
        calificacion.setIdCalificacion(resultado.getInt("idCalificacion"));

        double valor = resultado.getDouble("calificacion");
        if (!resultado.wasNull()) {
            calificacion.setValor(valor);
        }
        Date fecha = resultado.getDate("fechaRegistro");
        if (fecha != null) {
            calificacion.setFechaRegistro(fecha.toString());
        }
        calificacion.setIdResponsable(resultado.getInt("idResponsable"));
        return calificacion;
    }
}
