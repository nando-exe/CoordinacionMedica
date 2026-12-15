package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.interfaz.IGuardiaRepositorio;
import coordinacionmedica.servicio.entidad.EstudianteDeGuardia;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author yajseel
 */
public class GuardiaDAO implements IGuardiaRepositorio {

    private static final String CONSULTA_EXISTE_GUARDIA_ACTIVA =
            "SELECT 1 FROM Guardias WHERE estaActiva = 1 AND LOWER(nombre) = LOWER(?) " +
            "AND dias = ? AND horaInicio = ? AND horaFin = ?";
    private static final String CONSULTA_GUARDIA_ACTIVA_POR_ID =
            "SELECT 1 FROM Guardias WHERE idGuardia = ? AND estaActiva = 1";
    private static final String CONSULTA_ESTUDIANTES_DISPONIBLES =
            "SELECT e.idEstudiante, e.matricula, " +
            "CONCAT_WS(' ', p.nombre, p.apellidoPaterno, p.apellidoMaterno) AS nombreCompleto " +
            "FROM Estudiantes e " +
            "JOIN Personas p ON p.idPersona = e.idPersona " +
            "JOIN Usuarios u ON u.idUsuario = p.idUsuario " +
            "JOIN Asignaciones a ON a.idEstudiante = e.idEstudiante AND a.estatus = 'ACTIVA' " +
            "JOIN Horarios h ON h.idAsignacion = a.idAsignacion " +
            "WHERE u.estaActivo = 1 AND FIND_IN_SET(h.diaDeLaSemana, ?) > 0 " +
            "AND h.horaEntrada <= ? AND h.horaSalida >= ? " +
            "GROUP BY e.idEstudiante, e.matricula, p.nombre, p.apellidoPaterno, " +
            "p.apellidoMaterno " +
            "HAVING COUNT(DISTINCT h.diaDeLaSemana) = ? " +
            "ORDER BY nombreCompleto";
    private static final String CONSULTA_ESTUDIANTE_CUBRE_HORARIO =
            "SELECT 1 FROM Horarios h " +
            "JOIN Asignaciones a ON a.idAsignacion = h.idAsignacion " +
            "JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante " +
            "JOIN Personas p ON p.idPersona = e.idPersona " +
            "JOIN Usuarios u ON u.idUsuario = p.idUsuario " +
            "WHERE e.idEstudiante = ? AND a.estatus = 'ACTIVA' AND u.estaActivo = 1 " +
            "AND h.diaDeLaSemana = ? AND h.horaEntrada <= ? AND h.horaSalida >= ? LIMIT 1";
    private static final String CONSULTA_GUARDIAS_ACTIVAS =
            "SELECT g.idGuardia, g.nombre, g.descripcion, g.dias, g.horaInicio, g.horaFin, " +
            "g.estaActiva, e.idEstudiante, e.matricula, " +
            "CONCAT_WS(' ', p.nombre, p.apellidoPaterno, p.apellidoMaterno) AS nombreCompleto " +
            "FROM Guardias g " +
            "JOIN Estudiantes e ON e.idEstudiante = g.idEstudiante " +
            "JOIN Personas p ON p.idPersona = e.idPersona " +
            "WHERE g.estaActiva = 1 ORDER BY g.nombre, g.horaInicio";
    private static final String INSERTAR_GUARDIA =
            "INSERT INTO Guardias (nombre, descripcion, dias, horaInicio, horaFin, " +
            "idEstudiante, estaActiva) VALUES (?, ?, ?, ?, ?, ?, 1)";
    private static final String ACTUALIZAR_GUARDIA =
            "UPDATE Guardias SET nombre = ?, descripcion = ?, dias = ?, horaInicio = ?, " +
            "horaFin = ?, idEstudiante = ? WHERE idGuardia = ? AND estaActiva = 1";
    private static final String DAR_DE_BAJA_GUARDIA =
            "UPDATE Guardias SET estaActiva = 0 WHERE idGuardia = ? AND estaActiva = 1";

    @Override
    public boolean verificarSiExisteGuardiaActiva(String nombre, List<DiaSemana> dias,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_EXISTE_GUARDIA_ACTIVA)) {
            consulta.setString(1, nombre);
            consulta.setString(2, convertirDiasATexto(dias));
            consulta.setTime(3, Time.valueOf(horaInicio));
            consulta.setTime(4, Time.valueOf(horaFin));
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }

    @Override
    public boolean verificarSiGuardiaEstaActiva(int idGuardia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_GUARDIA_ACTIVA_POR_ID)) {
            consulta.setInt(1, idGuardia);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }

    @Override
    public List<EstudianteDeGuardia> obtenerEstudiantesDisponibles(List<DiaSemana> dias,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException {
        List<EstudianteDeGuardia> estudiantes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_ESTUDIANTES_DISPONIBLES)) {
            consulta.setString(1, convertirDiasATexto(dias));
            consulta.setTime(2, Time.valueOf(horaInicio));
            consulta.setTime(3, Time.valueOf(horaFin));
            consulta.setInt(4, dias.size());
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    estudiantes.add(mapearEstudiante(resultado));
                }
            }
        }
        return estudiantes;
    }

    @Override
    public boolean verificarSiEstudianteCubreHorario(int idEstudiante, DiaSemana dia,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_ESTUDIANTE_CUBRE_HORARIO)) {
            consulta.setInt(1, idEstudiante);
            consulta.setString(2, dia.name());
            consulta.setTime(3, Time.valueOf(horaInicio));
            consulta.setTime(4, Time.valueOf(horaFin));
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }

    @Override
    public List<Guardia> obtenerGuardiasActivas() throws SQLException {
        List<Guardia> guardiasActivas = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_GUARDIAS_ACTIVAS);
                ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                guardiasActivas.add(mapearGuardia(resultado));
            }
        }
        return guardiasActivas;
    }

    @Override
    public void guardarGuardia(Guardia guardia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement consulta = conexion.prepareStatement(INSERTAR_GUARDIA,
                    Statement.RETURN_GENERATED_KEYS)) {
                consulta.setString(1, guardia.obtenerNombre());
                consulta.setString(2, guardia.obtenerDescripcion());
                asignarHorario(consulta, guardia, 3);
                consulta.setInt(6, guardia.obtenerEstudiante().obtenerIdEstudiante());
                verificarUnaFilaAfectada(consulta.executeUpdate(),
                        "No se pudo registrar la guardia.");
                int idGuardia = obtenerIdGenerado(consulta);
                confirmarTransaccion(conexion);
                guardia.establecerIdGuardia(idGuardia);
                guardia.establecerEstaActiva(true);
            } catch (ConfirmacionTransaccionExcepcion excepcion) {
                throw excepcion;
            } catch (SQLException excepcion) {
                conexion.rollback();
                throw excepcion;
            }
        }
    }

    @Override
    public void actualizarGuardia(Guardia guardia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement consulta = conexion.prepareStatement(ACTUALIZAR_GUARDIA)) {
                consulta.setString(1, guardia.obtenerNombre());
                consulta.setString(2, guardia.obtenerDescripcion());
                asignarHorario(consulta, guardia, 3);
                consulta.setInt(6, guardia.obtenerEstudiante().obtenerIdEstudiante());
                consulta.setInt(7, guardia.obtenerIdGuardia());
                verificarUnaFilaAfectada(consulta.executeUpdate(),
                        "La guardia ya no está activa; no se actualizó.");
                confirmarTransaccion(conexion);
            } catch (ConfirmacionTransaccionExcepcion excepcion) {
                throw excepcion;
            } catch (SQLException excepcion) {
                conexion.rollback();
                throw excepcion;
            }
        }
    }

    @Override
    public boolean darDeBajaGuardia(int idGuardia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement consulta = conexion.prepareStatement(DAR_DE_BAJA_GUARDIA)) {
                consulta.setInt(1, idGuardia);
                int filasAfectadas = consulta.executeUpdate();
                confirmarTransaccion(conexion);
                return filasAfectadas == 1;
            } catch (ConfirmacionTransaccionExcepcion excepcion) {
                throw excepcion;
            } catch (SQLException excepcion) {
                conexion.rollback();
                throw excepcion;
            }
        }
    }

    private void verificarUnaFilaAfectada(int filasAfectadas, String mensaje)
            throws SQLException {
        if (filasAfectadas != 1) {
            throw new SQLException(mensaje);
        }
    }

    private void confirmarTransaccion(Connection conexion) throws SQLException {
        try {
            conexion.commit();
        } catch (SQLException excepcion) {
            try {
                conexion.rollback();
            } catch (SQLException excepcionAlRevertir) {
                excepcion.addSuppressed(excepcionAlRevertir);
            }
            throw new ConfirmacionTransaccionExcepcion(
                    "No se pudo confirmar la transaccion", excepcion);
        }
    }

    private int obtenerIdGenerado(Statement consulta) throws SQLException {
        try (ResultSet llaves = consulta.getGeneratedKeys()) {
            if (llaves.next()) {
                return llaves.getInt(1);
            }
            throw new SQLException("No se obtuvo el identificador generado");
        }
    }

    private Guardia mapearGuardia(ResultSet resultado) throws SQLException {
        Guardia guardia = new Guardia(resultado.getInt("idGuardia"),
                resultado.getString("nombre"), resultado.getString("descripcion"),
                convertirTextoADias(resultado.getString("dias")),
                resultado.getTime("horaInicio").toLocalTime(),
                resultado.getTime("horaFin").toLocalTime(), resultado.getBoolean("estaActiva"));
        guardia.establecerEstudiante(mapearEstudiante(resultado));
        return guardia;
    }

    private EstudianteDeGuardia mapearEstudiante(ResultSet resultado) throws SQLException {
        return new EstudianteDeGuardia(resultado.getInt("idEstudiante"),
                resultado.getString("matricula"), resultado.getString("nombreCompleto"));
    }

    private void asignarHorario(PreparedStatement consulta, Guardia guardia, int posicion)
            throws SQLException {
        consulta.setString(posicion, convertirDiasATexto(guardia.obtenerDias()));
        consulta.setTime(posicion + 1, Time.valueOf(guardia.obtenerHoraInicio()));
        consulta.setTime(posicion + 2, Time.valueOf(guardia.obtenerHoraFin()));
    }

    private String convertirDiasATexto(List<DiaSemana> dias) {
        List<String> nombres = new ArrayList<>();
        for (DiaSemana dia : dias) {
            nombres.add(dia.name());
        }
        return String.join(",", nombres);
    }

    private List<DiaSemana> convertirTextoADias(String texto) {
        List<DiaSemana> dias = new ArrayList<>();
        if (texto == null || texto.isEmpty()) {
            return dias;
        }
        for (String nombre : texto.split(",")) {
            dias.add(DiaSemana.valueOf(nombre.trim()));
        }
        return dias;
    }
}
