package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.interfaz.IPersonalRepositorio;
import coordinacionmedica.servicio.entidad.IntegrantePersonal;
import coordinacionmedica.servicio.entidad.enumeracion.RolPersonal;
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
public class IntegrantePersonalDAO implements IPersonalRepositorio {

    private static final String SELECCION_PERSONAL =
            "SELECT personal.idPersonal, persona.nombre, persona.apellidoPaterno, " +
            "persona.apellidoMaterno, personal.correo, personal.rolPersonal, " +
            "personal.especialidad, usuario.nombreUsuario, usuario.contrasenia, " +
            "usuario.estaActivo, personal.credencialesEnviadas " +
            "FROM Personal personal " +
            "JOIN Personas persona ON persona.idPersona = personal.idPersona " +
            "JOIN Usuarios usuario ON usuario.idUsuario = persona.idUsuario ";
    private static final String CONSULTA_EXISTE_CORREO =
            "SELECT 1 FROM Personal WHERE LOWER(correo) = LOWER(?)";
    private static final String CONSULTA_EXISTE_CORREO_EN_OTRO_INTEGRANTE_ACTIVO =
            "SELECT 1 FROM Personal personal " +
            "JOIN Personas persona ON persona.idPersona = personal.idPersona " +
            "JOIN Usuarios usuario ON usuario.idUsuario = persona.idUsuario " +
            "WHERE LOWER(personal.correo) = LOWER(?) AND personal.idPersonal <> ? " +
            "AND usuario.estaActivo = 1";
    private static final String CONSULTA_EXISTE_NOMBRE_USUARIO =
            "SELECT 1 FROM Usuarios WHERE LOWER(nombreUsuario) = LOWER(?)";
    private static final String CONSULTA_PERSONAL_ACTIVO =
            SELECCION_PERSONAL + "WHERE usuario.estaActivo = 1 " +
            "ORDER BY persona.nombre, persona.apellidoPaterno";
    private static final String CONSULTA_PERSONAL_POR_ID =
            SELECCION_PERSONAL + "WHERE personal.idPersonal = ?";
    private static final String CONSULTA_ESTUDIANTES_ACTIVOS_DEL_TUTOR =
            "SELECT COUNT(*) FROM Estudiantes estudiante " +
            "JOIN Tutores tutor ON tutor.idTutor = estudiante.idTutor " +
            "JOIN Personas persona ON persona.idPersona = estudiante.idPersona " +
            "JOIN Usuarios usuario ON usuario.idUsuario = persona.idUsuario " +
            "WHERE tutor.idPersonal = ? AND usuario.estaActivo = 1";

    private static final String INSERTAR_USUARIO =
            "INSERT INTO Usuarios (nombreUsuario, contrasenia, rol, estaActivo) " +
            "VALUES (?, ?, ?, 1)";
    private static final String INSERTAR_PERSONA =
            "INSERT INTO Personas (idUsuario, nombre, apellidoPaterno, apellidoMaterno) " +
            "VALUES (?, ?, ?, ?)";
    private static final String INSERTAR_PERSONAL =
            "INSERT INTO Personal (idPersona, correo, rolPersonal, especialidad, " +
            "credencialesEnviadas) VALUES (?, ?, ?, ?, ?)";
    private static final String GUARDAR_TUTOR =
            "INSERT INTO Tutores (idPersonal, nombre, apellidoPaterno, apellidoMaterno, " +
            "especialidad) VALUES (?, ?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), " +
            "apellidoPaterno = VALUES(apellidoPaterno), " +
            "apellidoMaterno = VALUES(apellidoMaterno), " +
            "especialidad = VALUES(especialidad)";

    private static final String MARCAR_CREDENCIALES_ENVIADAS =
            "UPDATE Personal SET credencialesEnviadas = 1 WHERE idPersonal = ?";
    private static final String ACTUALIZAR_PERSONA =
            "UPDATE Personas SET nombre = ?, apellidoPaterno = ?, apellidoMaterno = ? " +
            "WHERE idPersona = (SELECT idPersona FROM Personal WHERE idPersonal = ?)";
    private static final String ACTUALIZAR_PERSONAL =
            "UPDATE Personal SET correo = ?, rolPersonal = ?, especialidad = ? " +
            "WHERE idPersonal = ?";
    private static final String ACTUALIZAR_ROL_DE_USUARIO =
            "UPDATE Usuarios SET rol = ? WHERE idUsuario = " +
            "(SELECT persona.idUsuario FROM Personas persona " +
            "JOIN Personal personal ON personal.idPersona = persona.idPersona " +
            "WHERE personal.idPersonal = ?)";
    private static final String DAR_DE_BAJA_USUARIO =
            "UPDATE Usuarios SET estaActivo = 0 WHERE idUsuario = " +
            "(SELECT persona.idUsuario FROM Personas persona " +
            "JOIN Personal personal ON personal.idPersona = persona.idPersona " +
            "WHERE personal.idPersonal = ?) AND estaActivo = 1";

    @Override
    public boolean verificarSiExisteCorreo(String correo) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_EXISTE_CORREO)) {
            consulta.setString(1, correo);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }

    @Override
    public boolean verificarSiExisteCorreoEnOtroIntegranteActivo(String correo,
            int idPersonal) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_EXISTE_CORREO_EN_OTRO_INTEGRANTE_ACTIVO)) {
            consulta.setString(1, correo);
            consulta.setInt(2, idPersonal);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }

    @Override
    public boolean verificarSiExisteNombreUsuario(String nombreUsuario) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_EXISTE_NOMBRE_USUARIO)) {
            consulta.setString(1, nombreUsuario);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }

    @Override
    public void guardarPersonal(IntegrantePersonal personal) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                int idUsuario = insertarUsuario(conexion, personal);
                int idPersona = insertarPersona(conexion, idUsuario, personal);
                int idPersonal = insertarPersonal(conexion, idPersona, personal);
                personal.establecerIdPersonal(idPersonal);
                if (personal.obtenerRol() == RolPersonal.TUTOR) {
                    guardarTutor(conexion, personal);
                }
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
    public void marcarCredencialesComoEnviadas(int idPersonal) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                MARCAR_CREDENCIALES_ENVIADAS)) {
            consulta.setInt(1, idPersonal);
            consulta.executeUpdate();
        }
    }

    @Override
    public List<IntegrantePersonal> obtenerPersonalActivo() throws SQLException {
        List<IntegrantePersonal> personalActivo = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_PERSONAL_ACTIVO);
                ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                personalActivo.add(mapearPersonal(resultado));
            }
        }
        return personalActivo;
    }

    @Override
    public IntegrantePersonal obtenerPersonalPorId(int idPersonal) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_PERSONAL_POR_ID)) {
            consulta.setInt(1, idPersonal);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next() ? mapearPersonal(resultado) : null;
            }
        }
    }

    @Override
    public int contarEstudiantesActivosAsignados(int idPersonal) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_ESTUDIANTES_ACTIVOS_DEL_TUTOR)) {
            consulta.setInt(1, idPersonal);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next() ? resultado.getInt(1) : 0;
            }
        }
    }

    @Override
    public void actualizarPersonal(IntegrantePersonal personal) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                actualizarPersona(conexion, personal);
                actualizarDatosDePersonal(conexion, personal);
                actualizarRolDeUsuario(conexion, personal);
                if (personal.obtenerRol() == RolPersonal.TUTOR) {
                    guardarTutor(conexion, personal);
                }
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
    public boolean darDeBajaPersonal(int idPersonal) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement consulta = conexion.prepareStatement(DAR_DE_BAJA_USUARIO)) {
                consulta.setInt(1, idPersonal);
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

    private int insertarUsuario(Connection conexion, IntegrantePersonal personal)
            throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(INSERTAR_USUARIO,
                Statement.RETURN_GENERATED_KEYS)) {
            consulta.setString(1, personal.obtenerNombreUsuario());
            consulta.setString(2, personal.obtenerContrasenaCifrada());
            consulta.setString(3, obtenerRolDeUsuario(personal.obtenerRol()));
            verificarUnaFilaAfectada(consulta.executeUpdate(), "No se pudo registrar el usuario.");
            return obtenerIdGenerado(consulta);
        }
    }

    private int insertarPersona(Connection conexion, int idUsuario, IntegrantePersonal personal)
            throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(INSERTAR_PERSONA,
                Statement.RETURN_GENERATED_KEYS)) {
            consulta.setInt(1, idUsuario);
            consulta.setString(2, personal.obtenerNombre());
            consulta.setString(3, personal.obtenerApellidoPaterno());
            consulta.setString(4, personal.obtenerApellidoMaterno());
            verificarUnaFilaAfectada(consulta.executeUpdate(), "No se pudo registrar la persona.");
            return obtenerIdGenerado(consulta);
        }
    }

    private int insertarPersonal(Connection conexion, int idPersona, IntegrantePersonal personal)
            throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(INSERTAR_PERSONAL,
                Statement.RETURN_GENERATED_KEYS)) {
            consulta.setInt(1, idPersona);
            consulta.setString(2, personal.obtenerCorreo());
            consulta.setString(3, personal.obtenerRol().name());
            consulta.setString(4, personal.obtenerEspecialidad());
            consulta.setBoolean(5, personal.obtenerCredencialesEnviadas());
            verificarUnaFilaAfectada(consulta.executeUpdate(), "No se pudo registrar el personal.");
            return obtenerIdGenerado(consulta);
        }
    }

    private void guardarTutor(Connection conexion, IntegrantePersonal personal)
            throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(GUARDAR_TUTOR)) {
            consulta.setInt(1, personal.obtenerIdPersonal());
            consulta.setString(2, personal.obtenerNombre());
            consulta.setString(3, personal.obtenerApellidoPaterno());
            consulta.setString(4, personal.obtenerApellidoMaterno());
            consulta.setString(5, personal.obtenerEspecialidad());
            consulta.executeUpdate();
        }
    }

    private void actualizarPersona(Connection conexion, IntegrantePersonal personal)
            throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(ACTUALIZAR_PERSONA)) {
            consulta.setString(1, personal.obtenerNombre());
            consulta.setString(2, personal.obtenerApellidoPaterno());
            consulta.setString(3, personal.obtenerApellidoMaterno());
            consulta.setInt(4, personal.obtenerIdPersonal());
            verificarUnaFilaAfectada(consulta.executeUpdate(), "No se actualizó la persona.");
        }
    }

    private void actualizarDatosDePersonal(Connection conexion, IntegrantePersonal personal)
            throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(ACTUALIZAR_PERSONAL)) {
            consulta.setString(1, personal.obtenerCorreo());
            consulta.setString(2, personal.obtenerRol().name());
            consulta.setString(3, personal.obtenerEspecialidad());
            consulta.setInt(4, personal.obtenerIdPersonal());
            verificarUnaFilaAfectada(consulta.executeUpdate(),
                    "No se actualizaron los datos del personal.");
        }
    }

    private void actualizarRolDeUsuario(Connection conexion, IntegrantePersonal personal)
            throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(ACTUALIZAR_ROL_DE_USUARIO)) {
            consulta.setString(1, obtenerRolDeUsuario(personal.obtenerRol()));
            consulta.setInt(2, personal.obtenerIdPersonal());
            verificarUnaFilaAfectada(consulta.executeUpdate(),
                    "No se actualizó el rol del usuario.");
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

    private String obtenerRolDeUsuario(RolPersonal rol) {
        return rol == RolPersonal.COORDINADORA ? "COORDINADORA" : "PERSONAL";
    }

    private IntegrantePersonal mapearPersonal(ResultSet resultado) throws SQLException {
        IntegrantePersonal personal = new IntegrantePersonal();
        personal.establecerIdPersonal(resultado.getInt("idPersonal"));
        personal.establecerNombre(resultado.getString("nombre"));
        personal.establecerApellidoPaterno(resultado.getString("apellidoPaterno"));
        personal.establecerApellidoMaterno(resultado.getString("apellidoMaterno"));
        personal.establecerCorreo(resultado.getString("correo"));
        personal.establecerRol(RolPersonal.valueOf(resultado.getString("rolPersonal")));
        personal.establecerEspecialidad(resultado.getString("especialidad"));
        personal.establecerNombreUsuario(resultado.getString("nombreUsuario"));
        personal.establecerContrasenaCifrada(resultado.getString("contrasenia"));
        personal.establecerEstaActivo(resultado.getBoolean("estaActivo"));
        personal.establecerCredencialesEnviadas(resultado.getBoolean("credencialesEnviadas"));
        return personal;
    }
}
