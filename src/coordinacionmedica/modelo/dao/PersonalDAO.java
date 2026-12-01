/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IPersonalSesionRepository;
import coordinacionmedica.servicio.pojo.Personal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 *
 * @author andre
 */
public class PersonalDAO implements IPersonalSesionRepository {

    private static final String CONSULTA_OBTENER_POR_ID_PERSONA =
            "SELECT idPersonal, idPersona, correo, especialidad, numeroPersonal "
            + "FROM Personal "
            + "WHERE idPersona = ?";

    @Override
    public Optional<Personal> obtenerPorIdPersona(int idPersona) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement consulta = conexion.prepareStatement(CONSULTA_OBTENER_POR_ID_PERSONA)) {

            consulta.setInt(1, idPersona);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearPersonal(resultado));
                }
                return Optional.empty();
            }
        }
    }

    //Metodos auxiliares para mappear pojos

    private Personal mapearPersonal(ResultSet resultado) throws SQLException {
        Personal personal = new Personal();
        personal.setIdPersonal(resultado.getInt("idPersonal"));
        personal.setIdPersona(resultado.getInt("idPersona"));
        personal.setCorreo(resultado.getString("correo"));
        personal.setEspecialidad(resultado.getString("especialidad"));
        personal.setNumeroPersonal(resultado.getString("numeroPersonal"));
        return personal;
    }
}
