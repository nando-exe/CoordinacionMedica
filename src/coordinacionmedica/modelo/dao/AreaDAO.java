/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IAreaRepository;
import coordinacionmedica.servicio.pojo.Area;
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
public class AreaDAO implements IAreaRepository {

    private static final String CONSULTA_OBTENER_AREAS =
            "SELECT idArea, nombre, descripcion FROM Areas ORDER BY nombre";

    @Override
    public List<Area> obtenerAreas() throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement consulta = conexion.prepareStatement(CONSULTA_OBTENER_AREAS);
            ResultSet resultado = consulta.executeQuery()) {

            List<Area> areas = new ArrayList<>();
            while (resultado.next()) {
                Area area = new Area();
                area.setIdArea(resultado.getInt("idArea"));
                area.setNombre(resultado.getString("nombre"));
                area.setDescripcion(resultado.getString("descripcion"));
                areas.add(area);
            }
            return areas;
        }
    }
}
