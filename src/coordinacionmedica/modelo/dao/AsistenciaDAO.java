package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IAsistenciaRepositorio;
import coordinacionmedica.servicio.entidad.Asistencia;
import coordinacionmedica.servicio.entidad.enumeracion.EstadoAsistencia;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author andre
 */
public class AsistenciaDAO implements IAsistenciaRepositorio {

    /* Sección: consultas SQL de asistencias */
    private static final String CONSULTA_OBTENER_POR_FECHA =
            "SELECT idAsistencia, idAsignacion, fecha, horaEntrada, horaSalida, estado, " +
            "idSupervisor " +
            "FROM Asistencias " +
            "WHERE idAsignacion = ? AND fecha = ?";

    private static final String CONSULTA_OBTENER_HISTORIAL =
            "SELECT idAsistencia, idAsignacion, fecha, horaEntrada, horaSalida, estado, " +
            "idSupervisor " +
            "FROM Asistencias " +
            "WHERE idAsignacion = ? " +
            "ORDER BY fecha DESC";

    private static final String CONSULTA_REGISTRAR_ENTRADA =
            "INSERT INTO Asistencias (idAsignacion, fecha, horaEntrada, estado) " +
            "VALUES (?, ?, ?, ?)";

    private static final String CONSULTA_REGISTRAR_SALIDA =
            "UPDATE Asistencias SET horaSalida = ?, estado = ? " +
            "WHERE idAsistencia = ? AND horaSalida IS NULL";

    private static final String CONSULTA_REGISTRAR_EXTEMPORANEA =
            "INSERT INTO Asistencias (idAsignacion, fecha, horaEntrada, horaSalida, estado, " +
            "idSupervisor) " +
            "VALUES (?, ?, ?, ?, 'EXTEMPORANEA', ?)";

    private static final String CONSULTA_MODIFICAR_A_EXTEMPORANEA =
            "UPDATE Asistencias " +
            "SET horaEntrada = ?, horaSalida = ?, estado = 'EXTEMPORANEA', idSupervisor = ? " +
            "WHERE idAsignacion = ? AND fecha = ? AND estado IN ('INCOMPLETA', 'ANOMALA')";

    /* Sección: consulta de asistencias */
    @Override
    public Optional<Asistencia> obtenerAsistencia(int idAsignacion,
            LocalDate fecha) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_OBTENER_POR_FECHA)) {

            consulta.setInt(1, idAsignacion);
            consulta.setDate(2, Date.valueOf(fecha));

            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearAsistencia(resultado));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Asistencia> obtenerAsistencias(int idAsignacion) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_OBTENER_HISTORIAL)) {
            consulta.setInt(1, idAsignacion);
            try (ResultSet resultado = consulta.executeQuery()) {
                List<Asistencia> asistencias = new ArrayList<>();
                while (resultado.next()) {
                    asistencias.add(mapearAsistencia(resultado));
                }
                return asistencias;
            }
        }
    }

    /* Sección: registro y modificación de asistencias */
    @Override
    public boolean registrarEntrada(Asistencia asistencia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_REGISTRAR_ENTRADA)) {

            consulta.setInt(1, asistencia.obtenerIdAsignacion());
            consulta.setDate(2, Date.valueOf(asistencia.obtenerFecha()));
            consulta.setTime(3, Time.valueOf(asistencia.obtenerHoraEntrada()));
            consulta.setString(4, asistencia.obtenerEstado().name());

            return consulta.executeUpdate() == 1;
        }
    }

    @Override
    public boolean registrarSalida(int idAsistencia, LocalTime horaSalida,
            EstadoAsistencia estado) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_REGISTRAR_SALIDA)) {

            consulta.setTime(1, Time.valueOf(horaSalida));
            consulta.setString(2, estado.name());
            consulta.setInt(3, idAsistencia);

            return consulta.executeUpdate() == 1;
        }
    }

    @Override
    public boolean registrarExtemporanea(Asistencia asistencia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_REGISTRAR_EXTEMPORANEA)) {

            consulta.setInt(1, asistencia.obtenerIdAsignacion());
            consulta.setDate(2, Date.valueOf(asistencia.obtenerFecha()));
            consulta.setTime(3, Time.valueOf(asistencia.obtenerHoraEntrada()));
            consulta.setTime(4, Time.valueOf(asistencia.obtenerHoraSalida()));
            consulta.setInt(5, asistencia.obtenerIdSupervisor());

            return consulta.executeUpdate() == 1;
        }
    }

    @Override
    public boolean modificarAExtemporanea(Asistencia asistencia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_MODIFICAR_A_EXTEMPORANEA)) {

            consulta.setTime(1, Time.valueOf(asistencia.obtenerHoraEntrada()));
            consulta.setTime(2, Time.valueOf(asistencia.obtenerHoraSalida()));
            consulta.setInt(3, asistencia.obtenerIdSupervisor());
            consulta.setInt(4, asistencia.obtenerIdAsignacion());
            consulta.setDate(5, Date.valueOf(asistencia.obtenerFecha()));

            return consulta.executeUpdate() == 1;
        }
    }

    /* Sección: conversión de cada fila del resultado a su entidad */
    private Asistencia mapearAsistencia(ResultSet resultado) throws SQLException {
        Asistencia asistencia = new Asistencia();
        asistencia.establecerIdAsistencia(resultado.getInt("idAsistencia"));
        asistencia.establecerIdAsignacion(resultado.getInt("idAsignacion"));
        asistencia.establecerFecha(resultado.getDate("fecha").toLocalDate());
        asistencia.establecerHoraEntrada(resultado.getTime("horaEntrada").toLocalTime());
        Time horaSalida = resultado.getTime("horaSalida");
        if (horaSalida != null) {
            asistencia.establecerHoraSalida(horaSalida.toLocalTime());
        }
        asistencia.establecerEstado(EstadoAsistencia.valueOf(resultado.getString("estado")));
        int idSupervisor = resultado.getInt("idSupervisor");
        asistencia.establecerIdSupervisor(resultado.wasNull() ? null : idSupervisor);
        return asistencia;
    }
}
