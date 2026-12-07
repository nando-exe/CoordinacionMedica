package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IUsuarioRepositorio;
import coordinacionmedica.servicio.entidad.Persona;
import coordinacionmedica.servicio.entidad.Usuario;
import coordinacionmedica.servicio.entidad.enumeracion.Rol;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author andre
 */
public class UsuarioDAO implements IUsuarioRepositorio {

    /* Sección: consultas SQL de usuarios */
    private static final String SELECT_USUARIO_CON_PERSONA =
            "SELECT usuario.idUsuario, usuario.nombreUsuario, usuario.rol, usuario.estaActivo, " +
            "persona.idPersona, persona.nombre, persona.apellidoPaterno, persona.apellidoMaterno " +
            "FROM Usuarios usuario " +
            "INNER JOIN Personas persona ON persona.idUsuario = usuario.idUsuario ";

    private static final String CONSULTA_OBTENER_POR_CREDENCIALES =
            SELECT_USUARIO_CON_PERSONA +
            "WHERE usuario.nombreUsuario = ? AND usuario.contrasenia = ?";

    private static final String CONSULTA_NOMBRES_SIMILARES =
            "SELECT nombreUsuario FROM Usuarios " +
            "WHERE nombreUsuario = ? OR nombreUsuario REGEXP ?";

    private static final String CONSULTA_OBTENER_NOMBRE_USUARIO =
            "SELECT nombreUsuario FROM Usuarios WHERE idUsuario = ?";

    /* Sección: inicio de sesión y nombres de usuario */
    @Override
    public Optional<Usuario> obtenerPorCredenciales(String nombreUsuario,
            String contraseniaCifrada) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_OBTENER_POR_CREDENCIALES)) {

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
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_NOMBRES_SIMILARES)) {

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
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_OBTENER_NOMBRE_USUARIO)) {

            consulta.setInt(1, idUsuario);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(resultado.getString("nombreUsuario"));
                }
                return Optional.empty();
            }
        }
    }

    /* Sección: conversion de cada fila del resultado a su entidad */

    private Usuario mapearUsuario(ResultSet resultado) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.establecerIdUsuario(resultado.getInt("idUsuario"));
        usuario.establecerNombreUsuario(resultado.getString("nombreUsuario"));
        usuario.establecerRol(Rol.valueOf(resultado.getString("rol")));
        usuario.establecerEstaActivo(resultado.getBoolean("estaActivo"));
        usuario.establecerPersona(mapearPersona(resultado));
        return usuario;
    }

    private Persona mapearPersona(ResultSet resultado) throws SQLException {
        Persona persona = new Persona();
        persona.establecerIdPersona(resultado.getInt("idPersona"));
        persona.establecerIdUsuario(resultado.getInt("idUsuario"));
        persona.establecerNombre(resultado.getString("nombre"));
        persona.establecerApellidoPaterno(resultado.getString("apellidoPaterno"));
        persona.establecerApellidoMaterno(resultado.getString("apellidoMaterno"));
        return persona;
    }
}
