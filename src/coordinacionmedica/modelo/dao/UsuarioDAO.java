/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IUsuarioRepository;
import coordinacionmedica.servicio.pojo.Usuario;
import coordinacionmedica.servicio.pojo.enumeraciones.Rol;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 *
 * @author andre
 */
public class UsuarioDAO implements IUsuarioRepository {

    private static final String COLUMNAS_USUARIO =
            "idUsuario, nombre, apellidoPaterno, apellidoMaterno, "
            + "nombreUsuario, contrasenia, rol, estaActivo";

    private static final String CONSULTA_OBTENER_POR_CREDENCIALES =
            "SELECT u.idUsuario, p.nombre, p.apellidoPaterno, p.apellidoMaterno,\n" +
"       u.nombreUsuario, u.contrasenia, u.rol, u.estaActivo\n" +
"FROM Usuarios u\n" +
"INNER JOIN (\n" +
"    SELECT idUsuario, idPersona FROM Personal\n" +
"    UNION ALL\n" +
"    SELECT idUsuario, idPersona FROM Estudiantes\n" +
") cuenta ON cuenta.idUsuario = u.idUsuario\n" +
"INNER JOIN Personas p ON p.idPersona = cuenta.idPersona\n" +
"WHERE u.nombreUsuario = ? AND u.contrasenia = ?";

    @Override
    public Optional<Usuario> obtenerPorCredenciales(String nombreUsuario, String contraseniaCifrada) {
        try (Connection conexion = ConexionBD.obtenerConexion();
            
            PreparedStatement ps = conexion.prepareStatement(CONSULTA_OBTENER_POR_CREDENCIALES)) {
            ps.setString(1, nombreUsuario);
            ps.setString(2, contraseniaCifrada);
            try (ResultSet resultado = ps.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearUsuario(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error de conexion con la base de datos", ex);
        }
    }

    private Usuario mapearUsuario(ResultSet resultado) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(resultado.getInt("idUsuario"));
        usuario.setNombre(resultado.getString("nombre"));
        usuario.setApellidoPaterno(resultado.getString("apellidoPaterno"));
        usuario.setApellidoMaterno(resultado.getString("apellidoMaterno"));
        usuario.setNombreUsuario(resultado.getString("nombreUsuario"));
        usuario.setContrasenia(resultado.getString("contrasenia"));
        usuario.setRol(convertirRol(resultado.getString("rol")));
        usuario.setEstaActivo(resultado.getBoolean("estaActivo"));
        return usuario;
    }

    private Rol convertirRol(String rol) {
        try {
            return Rol.valueOf(rol);
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new RuntimeException("Rol desconocido en la base de datos: " + rol, ex);
        }
    }
}
