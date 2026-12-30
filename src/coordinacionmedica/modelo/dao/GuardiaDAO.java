package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.interfaz.IGuardiaRepositorio;
import coordinacionmedica.servicio.entidad.EstudianteDeGuardia;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.Horario;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author yajseel
 */
public class GuardiaDAO implements IGuardiaRepositorio {

    private static final String ORDEN_DE_DIAS = "FIELD(h.diaDeLaSemana, 'LUNES', 'MARTES', " +
            "'MIERCOLES', 'JUEVES', 'VIERNES', 'SABADO', 'DOMINGO')";
    private static final String CONSULTA_EXISTE_OTRA_GUARDIA_IGUAL =
            "SELECT 1 FROM Guardias WHERE estaActiva = 1 AND LOWER(nombre) = LOWER(?) " +
            "AND dias = ? AND horaInicio = ? AND horaFin = ? AND idGuardia <> ?";
    private static final String CONSULTA_GUARDIA_ACTIVA_POR_ID =
            "SELECT 1 FROM Guardias WHERE idGuardia = ? AND estaActiva = 1";
    private static final String CONSULTA_HORARIOS_DE_ESTUDIANTES =
            "SELECT e.idEstudiante, e.matricula, " +
            "CONCAT_WS(' ', p.nombre, p.apellidoPaterno, p.apellidoMaterno) AS nombreCompleto, " +
            "h.idHorario, h.idAsignacion, h.diaDeLaSemana, h.horaEntrada, h.horaSalida " +
            "FROM Estudiantes e " +
            "JOIN Personas p ON p.idPersona = e.idPersona " +
            "JOIN Usuarios u ON u.idUsuario = p.idUsuario " +
            "JOIN Asignaciones a ON a.idEstudiante = e.idEstudiante AND a.estatus = 'ACTIVA' " +
            "AND a.fechaInicio <= CURDATE() AND (a.fechaFin IS NULL OR a.fechaFin >= CURDATE()) " +
            "JOIN Horarios h ON h.idAsignacion = a.idAsignacion " +
            "WHERE u.estaActivo = 1 " +
            "ORDER BY nombreCompleto, e.idEstudiante, " + ORDEN_DE_DIAS + ", h.horaEntrada";
    private static final String CONSULTA_HORARIO_DE_CLASES =
            "SELECT h.idHorario, h.idAsignacion, h.diaDeLaSemana, h.horaEntrada, h.horaSalida " +
            "FROM Horarios h " +
            "JOIN Asignaciones a ON a.idAsignacion = h.idAsignacion " +
            "JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante " +
            "JOIN Personas p ON p.idPersona = e.idPersona " +
            "JOIN Usuarios u ON u.idUsuario = p.idUsuario " +
            "WHERE a.idEstudiante = ? AND a.estatus = 'ACTIVA' AND u.estaActivo = 1 " +
            "AND a.fechaInicio <= CURDATE() AND (a.fechaFin IS NULL OR a.fechaFin >= CURDATE()) " +
            "ORDER BY " + ORDEN_DE_DIAS + ", h.horaEntrada";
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
    public boolean verificarSiExisteOtraGuardiaIgual(Guardia guardia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_EXISTE_OTRA_GUARDIA_IGUAL)) {
            consulta.setString(1, guardia.obtenerNombre());
            consulta.setString(2, convertirDiasATexto(guardia.obtenerDias()));
            consulta.setTime(3, Time.valueOf(guardia.obtenerHoraInicio()));
            consulta.setTime(4, Time.valueOf(guardia.obtenerHoraFin()));
            consulta.setInt(5, guardia.obtenerIdGuardia());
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
    public Map<EstudianteDeGuardia, List<Horario>> obtenerHorariosDeEstudiantes()
            throws SQLException {
        Map<EstudianteDeGuardia, List<Horario>> horariosPorEstudiante = new LinkedHashMap<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_HORARIOS_DE_ESTUDIANTES);
                ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                horariosPorEstudiante.computeIfAbsent(mapearEstudiante(resultado),
                        estudiante -> new ArrayList<>()).add(mapearHorario(resultado));
            }
        }
        return horariosPorEstudiante;
    }

    @Override
    public List<Horario> obtenerHorarioDeClases(int idEstudiante) throws SQLException {
        List<Horario> horarios = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_HORARIO_DE_CLASES)) {
            consulta.setInt(1, idEstudiante);
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    horarios.add(mapearHorario(resultado));
                }
            }
        }
        return horarios;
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

    private Horario mapearHorario(ResultSet resultado) throws SQLException {
        return new Horario(resultado.getInt("idHorario"), resultado.getInt("idAsignacion"),
                DiaSemana.valueOf(resultado.getString("diaDeLaSemana")),
                resultado.getTime("horaEntrada").toLocalTime(),
                resultado.getTime("horaSalida").toLocalTime());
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
