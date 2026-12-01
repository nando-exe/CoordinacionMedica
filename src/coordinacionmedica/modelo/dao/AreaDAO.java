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
 * @author Mgg12
 */
public class AreaDAO implements IAreaRepository {

    @Override
    public List<Area> obtenerAreas() {
        try {
            return consultarAreas();
        } catch (SQLException excepcion) {
            throw new IllegalStateException("Error al consultar las areas", excepcion);
        }
    }

    @Override
    public List<Area> consultarAreas() throws SQLException {
        List<Area> areas = new ArrayList<>();
        String consulta = "SELECT idArea, nombre, descripcion FROM Areas ORDER BY nombre";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Area area = new Area();
                area.establecerIdArea(resultado.getInt("idArea"));
                area.establecerNombre(resultado.getString("nombre"));
                area.establecerDescripcion(resultado.getString("descripcion"));
                areas.add(area);
            }
        }
        return areas;
    }

    @Override
    public boolean existeNombreArea(String nombre) throws SQLException {
        String consulta = "SELECT COUNT(*) FROM Areas WHERE nombre = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, nombre);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
                return false;
            }
        }
    }

    @Override
    public void registrarArea(Area area) throws SQLException {
        String consulta = "INSERT INTO Areas (nombre, descripcion) VALUES (?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, area.obtenerNombre());
            sentencia.setString(2, area.obtenerDescripcion());
            sentencia.executeUpdate();
        }
    }
}
