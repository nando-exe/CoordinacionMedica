package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.interfaz.IGuardiaRepositorio;
import coordinacionmedica.servicio.entidad.BloqueHorario;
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
    private static final String CONSULTA_HAY_CLASES_EN_HORARIO =
            "SELECT 1 FROM Horarios h " +
            "JOIN Asignaciones a ON a.idAsignacion = h.idAsignacion " +
            "WHERE a.estatus = 'ACTIVA' AND h.diaDeLaSemana = ? " +
            "AND h.horaEntrada <= ? AND h.horaSalida >= ? LIMIT 1";
    private static final String CONSULTA_BLOQUES_DE_CLASES =
            "SELECT h.horaEntrada, h.horaSalida, h.diaDeLaSemana FROM Horarios h " +
            "JOIN Asignaciones a ON a.idAsignacion = h.idAsignacion " +
            "WHERE a.estatus = 'ACTIVA' " +
            "GROUP BY h.horaEntrada, h.horaSalida, h.diaDeLaSemana " +
            "ORDER BY h.horaEntrada, h.horaSalida";
    private static final String CONSULTA_GUARDIAS_ACTIVAS =
            "SELECT idGuardia, nombre, descripcion, dias, horaInicio, horaFin, estaActiva " +
            "FROM Guardias WHERE estaActiva = 1 ORDER BY nombre, horaInicio";
    private static final String INSERTAR_GUARDIA =
            "INSERT INTO Guardias (nombre, descripcion, dias, horaInicio, horaFin, " +
            "estaActiva) VALUES (?, ?, ?, ?, ?, 1)";
    private static final String ACTUALIZAR_GUARDIA =
            "UPDATE Guardias SET nombre = ?, descripcion = ?, dias = ?, horaInicio = ?, " +
            "horaFin = ? WHERE idGuardia = ? AND estaActiva = 1";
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
    public List<BloqueHorario> obtenerBloquesDeClases() throws SQLException {
        List<BloqueHorario> bloques = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_BLOQUES_DE_CLASES);
                ResultSet resultado = consulta.executeQuery()) {
            List<DiaSemana> dias = new ArrayList<>();
            LocalTime horaInicio = null;
            LocalTime horaFin = null;
            while (resultado.next()) {
                LocalTime entrada = resultado.getTime("horaEntrada").toLocalTime();
                LocalTime salida = resultado.getTime("horaSalida").toLocalTime();
                if (!entrada.equals(horaInicio) || !salida.equals(horaFin)) {
                    agregarBloque(bloques, dias, horaInicio, horaFin);
                    dias = new ArrayList<>();
                    horaInicio = entrada;
                    horaFin = salida;
                }
                dias.add(DiaSemana.valueOf(resultado.getString("diaDeLaSemana")));
            }
            agregarBloque(bloques, dias, horaInicio, horaFin);
        }
        return bloques;
    }

    private void agregarBloque(List<BloqueHorario> bloques, List<DiaSemana> dias,
            LocalTime horaInicio, LocalTime horaFin) {
        if (!dias.isEmpty()) {
            bloques.add(new BloqueHorario(dias, horaInicio, horaFin));
        }
    }

    @Override
    public boolean verificarSiHayClasesEnHorario(DiaSemana dia, LocalTime horaInicio,
            LocalTime horaFin) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_HAY_CLASES_EN_HORARIO)) {
            consulta.setString(1, dia.name());
            consulta.setTime(2, Time.valueOf(horaInicio));
            consulta.setTime(3, Time.valueOf(horaFin));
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
                consulta.setInt(6, guardia.obtenerIdGuardia());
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
        return new Guardia(resultado.getInt("idGuardia"), resultado.getString("nombre"),
                resultado.getString("descripcion"),
                convertirTextoADias(resultado.getString("dias")),
                resultado.getTime("horaInicio").toLocalTime(),
                resultado.getTime("horaFin").toLocalTime(), resultado.getBoolean("estaActiva"));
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
