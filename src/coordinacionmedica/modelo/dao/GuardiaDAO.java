package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.interfaz.IGuardiaRepositorio;
import coordinacionmedica.servicio.entidad.Guardia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * @author yajseel
 */
public class GuardiaDAO implements IGuardiaRepositorio {

    /* Sección: consultas SQL de guardias */
    private static final String CONSULTA_EXISTE_OTRA_GUARDIA_ACTIVA =
            "SELECT 1 FROM Guardias WHERE estaActiva = 1 AND LOWER(nombre) = LOWER(?) " +
            "AND LOWER(horario) = LOWER(?) AND idGuardia <> ?";
    private static final String CONSULTA_GUARDIA_ACTIVA_POR_ID =
            "SELECT 1 FROM Guardias WHERE idGuardia = ? AND estaActiva = 1";
    private static final String CONSULTA_GUARDIAS_ACTIVAS =
            "SELECT idGuardia, nombre, descripcion, horario, estaActiva FROM Guardias " +
            "WHERE estaActiva = 1 ORDER BY nombre, horario";
    private static final String INSERTAR_GUARDIA =
            "INSERT INTO Guardias (nombre, descripcion, horario, estaActiva) " +
            "VALUES (?, ?, ?, 1)";
    private static final String ACTUALIZAR_GUARDIA =
            "UPDATE Guardias SET nombre = ?, descripcion = ?, horario = ? WHERE idGuardia = ?";
    private static final String DAR_DE_BAJA_GUARDIA =
            "UPDATE Guardias SET estaActiva = 0 WHERE idGuardia = ?";

    /* Las guardias no tienen identificador 0, asi que con ese valor la consulta de
       "otra guardia" revisa todo el catalogo */
    private static final int ID_GUARDIA_INEXISTENTE = 0;

    /* Sección: validaciones del catálogo de guardias */
    @Override
    public boolean verificarSiExisteGuardiaActiva(String nombre, String horario)
            throws SQLException {
        return verificarSiExisteOtraGuardiaActiva(nombre, horario, ID_GUARDIA_INEXISTENTE);
    }

    @Override
    public boolean verificarSiExisteOtraGuardiaActiva(String nombre, String horario,
            int idGuardia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_EXISTE_OTRA_GUARDIA_ACTIVA)) {
            consulta.setString(1, nombre);
            consulta.setString(2, horario);
            consulta.setInt(3, idGuardia);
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

    /* Sección: consulta del catálogo de guardias */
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

    /* Sección: registro, modificación y baja de guardias */
    @Override
    public void guardarGuardia(Guardia guardia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement consulta = conexion.prepareStatement(INSERTAR_GUARDIA,
                    Statement.RETURN_GENERATED_KEYS)) {
                consulta.setString(1, guardia.obtenerNombre());
                consulta.setString(2, guardia.obtenerDescripcion());
                consulta.setString(3, guardia.obtenerHorario());
                consulta.executeUpdate();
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
                consulta.setString(3, guardia.obtenerHorario());
                consulta.setInt(4, guardia.obtenerIdGuardia());
                consulta.executeUpdate();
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
    public void darDeBajaGuardia(int idGuardia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement consulta = conexion.prepareStatement(DAR_DE_BAJA_GUARDIA)) {
                consulta.setInt(1, idGuardia);
                consulta.executeUpdate();
                confirmarTransaccion(conexion);
            } catch (ConfirmacionTransaccionExcepcion excepcion) {
                throw excepcion;
            } catch (SQLException excepcion) {
                conexion.rollback();
                throw excepcion;
            }
        }
    }

    /* Sección: confirmación de la transacción y conversión de filas a entidades */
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
                resultado.getString("descripcion"), resultado.getString("horario"),
                resultado.getBoolean("estaActiva"));
    }
}
