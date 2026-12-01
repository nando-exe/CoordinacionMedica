/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IUsuarioRepository;
import coordinacionmedica.servicio.pojo.Persona;
import coordinacionmedica.servicio.pojo.Usuario;
import coordinacionmedica.servicio.pojo.enumeraciones.Rol;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author andre
 */
public class UsuarioDAO implements IUsuarioRepository {
    
    private static final String SELECT_USUARIO_CON_PERSONA =
            "SELECT usuario.idUsuario, usuario.nombreUsuario, usuario.rol, usuario.estaActivo, "
            + "persona.idPersona, persona.nombre, persona.apellidoPaterno, persona.apellidoMaterno "
            + "FROM Usuarios usuario "
            + "INNER JOIN Personas persona ON persona.idUsuario = usuario.idUsuario ";

    private static final String CONSULTA_OBTENER_POR_CREDENCIALES =
            SELECT_USUARIO_CON_PERSONA
            + "WHERE usuario.nombreUsuario = ? AND usuario.contrasenia = ?";

    // La base exacta (jperez) o la base seguida de numeros (jperez2, jperez3...)
    private static final String CONSULTA_NOMBRES_SIMILARES =
            "SELECT nombreUsuario FROM Usuarios "
            + "WHERE nombreUsuario = ? OR nombreUsuario REGEXP ?";

    private static final String CONSULTA_OBTENER_NOMBRE_USUARIO =
            "SELECT nombreUsuario FROM Usuarios WHERE idUsuario = ?";

    @Override
    public Optional<Usuario> obtenerPorCredenciales(String nombreUsuario, String contraseniaCifrada) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement consulta = conexion.prepareStatement(CONSULTA_OBTENER_POR_CREDENCIALES)) {

            consulta.setString(1, nombreUsuario);
            consulta.setString(2, contraseniaCifrada);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearUsuario(resultado));
                }
                return Optional.empty();
            }
        }

    }

    @Override
    public List<String> obtenerNombresUsuarioSimilares(String base) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement consulta = conexion.prepareStatement(CONSULTA_NOMBRES_SIMILARES)) {

            consulta.setString(1, base);
            consulta.setString(2, "^" + base + "[0-9]+$");

            try (ResultSet resultado = consulta.executeQuery()) {
                List<String> nombres = new ArrayList<>();
                while (resultado.next()) {
                    nombres.add(resultado.getString("nombreUsuario"));
                }
                return nombres;
            }
        }
    }

    @Override
    public Optional<String> obtenerNombreUsuario(int idUsuario) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement consulta = conexion.prepareStatement(CONSULTA_OBTENER_NOMBRE_USUARIO)) {

            consulta.setInt(1, idUsuario);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(resultado.getString("nombreUsuario"));
                }
                return Optional.empty();
            }
        }
    }

    //Metodos auxiliares para mappear pojos
    
    private Usuario mapearUsuario(ResultSet resultado) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(resultado.getInt("idUsuario"));
        usuario.setNombreUsuario(resultado.getString("nombreUsuario"));
        usuario.setRol(Rol.valueOf(resultado.getString("rol")));
        usuario.setEstaActivo(resultado.getBoolean("estaActivo"));
        usuario.setPersona(mapearPersona(resultado));
        return usuario;
    }

    private Persona mapearPersona(ResultSet resultado) throws SQLException {
        Persona persona = new Persona();
        persona.setIdPersona(resultado.getInt("idPersona"));
        persona.setIdUsuario(resultado.getInt("idUsuario"));
        persona.setNombre(resultado.getString("nombre"));
        persona.setApellidoPaterno(resultado.getString("apellidoPaterno"));
        persona.setApellidoMaterno(resultado.getString("apellidoMaterno"));
        return persona;
    }
    
    
}
