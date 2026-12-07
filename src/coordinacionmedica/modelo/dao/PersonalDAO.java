package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IPersonalSesionRepositorio;
import coordinacionmedica.servicio.entidad.Personal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * @author yajseel
 */
public class PersonalDAO implements IPersonalSesionRepositorio {

    private static final String CONSULTA_OBTENER_POR_ID_PERSONA =
            "SELECT idPersonal, idPersona, correo, especialidad, numeroPersonal " +
            "FROM Personal " +
            "WHERE idPersona = ?";

    /* Sección: consulta del personal que inicia sesión */
    @Override
    public Optional<Personal> obtenerPorIdPersona(int idPersona) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_OBTENER_POR_ID_PERSONA)) {

            consulta.setInt(1, idPersona);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearPersonal(resultado));
                }
                return Optional.empty();
            }
        }
    }

    /* Sección: conversion de cada fila del resultado a su entidad */

    private Personal mapearPersonal(ResultSet resultado) throws SQLException {
        Personal personal = new Personal();
        personal.establecerIdPersonal(resultado.getInt("idPersonal"));
        personal.establecerIdPersona(resultado.getInt("idPersona"));
        personal.establecerCorreo(resultado.getString("correo"));
        personal.establecerEspecialidad(resultado.getString("especialidad"));
        personal.establecerNumeroPersonal(resultado.getString("numeroPersonal"));
        return personal;
    }
}
