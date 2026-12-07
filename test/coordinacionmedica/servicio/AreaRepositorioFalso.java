package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.Area;
import coordinacionmedica.servicio.interfaz.IAreaRepositorio;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Mgg12
 */
public class AreaRepositorioFalso implements IAreaRepositorio {

    private final List<Area> areasAlmacenadas = new ArrayList<>();
    private boolean debeFallarLaConexion = false;

    /* Sección: control del repositorio falso desde las pruebas */
    public void establecerDebeFallarLaConexion(boolean debeFallarLaConexion) {
        this.debeFallarLaConexion = debeFallarLaConexion;
    }

    /* Sección: implementación en memoria del repositorio */
    @Override
    public List<Area> obtenerAreas() throws SQLException {
        return new ArrayList<>(areasAlmacenadas);
    }

    @Override
    public boolean verificarSiExisteArea(String nombre) throws SQLException {
        for (Area area : areasAlmacenadas) {
            if (area.obtenerNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void registrarArea(Area area) throws SQLException {
        if (debeFallarLaConexion) {
            throw new SQLException("Error de conexion simulado");
        }
        area.establecerIdArea(areasAlmacenadas.size() + 1);
        areasAlmacenadas.add(area);
    }
}
