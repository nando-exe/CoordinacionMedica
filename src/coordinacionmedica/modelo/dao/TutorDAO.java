/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.ITutorRepository;
import coordinacionmedica.servicio.pojo.Tutor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author andre
 */
public class TutorDAO implements ITutorRepository {

    private static final String CONSULTA_OBTENER_TUTORES =
            "SELECT idTutor, nombre, apellidoPaterno, apellidoMaterno, especialidad "
            + "FROM Tutores ORDER BY nombre, apellidoPaterno";

    @Override
    public List<Tutor> obtenerTutores() throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement consulta = conexion.prepareStatement(CONSULTA_OBTENER_TUTORES);
            ResultSet resultado = consulta.executeQuery()) {

            List<Tutor> tutores = new ArrayList<>();
            while (resultado.next()) {
                Tutor tutor = new Tutor();
                tutor.setIdTutor(resultado.getInt("idTutor"));
                tutor.setNombre(resultado.getString("nombre"));
                tutor.setApellidoPaterno(resultado.getString("apellidoPaterno"));
                tutor.setApellidoMaterno(resultado.getString("apellidoMaterno"));
                tutor.setEspecialidad(resultado.getString("especialidad"));
                tutores.add(tutor);
            }
            return tutores;
        }
    }
}
