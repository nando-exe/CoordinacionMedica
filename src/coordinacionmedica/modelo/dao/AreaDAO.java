package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.entidad.Area;
import coordinacionmedica.servicio.interfaz.IAreaRepositorio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * @author andre
 */
public class AreaDAO implements IAreaRepositorio {

    /* Sección: consultas SQL de áreas */
    private static final String CONSULTA_OBTENER_AREAS =
            "SELECT idArea, nombre, descripcion FROM Areas ORDER BY nombre";
    private static final String CONSULTA_EXISTE_AREA =
            "SELECT 1 FROM Areas WHERE LOWER(nombre) = LOWER(?)";
    private static final String INSERTAR_AREA =
            "INSERT INTO Areas (nombre, descripcion) VALUES (?, ?)";

    /* Sección: consulta de áreas */
    @Override
    public List<Area> obtenerAreas() throws SQLException {
        List<Area> areas = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_OBTENER_AREAS);
                ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                areas.add(new Area(resultado.getInt("idArea"), resultado.getString("nombre"),
                        resultado.getString("descripcion")));
            }
        }
        return areas;
    }

    /* Sección: registro de áreas */
    @Override
    public boolean verificarSiExisteArea(String nombre) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_EXISTE_AREA)) {
            consulta.setString(1, nombre);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }

    @Override
    public void registrarArea(Area area) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(INSERTAR_AREA,
                Statement.RETURN_GENERATED_KEYS)) {
            consulta.setString(1, area.obtenerNombre());
            consulta.setString(2, area.obtenerDescripcion());
            consulta.executeUpdate();
            try (ResultSet llaves = consulta.getGeneratedKeys()) {
                if (llaves.next()) {
                    area.establecerIdArea(llaves.getInt(1));
                }
            }
        }
    }
}
