package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.Area;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroArea;
import coordinacionmedica.servicio.interfaz.IAreaRepositorio;
import java.sql.SQLException;
import java.util.List;

/**
 * @author andre
 */
public class AreaServicio {

    private final IAreaRepositorio areaRepositorio;

    public AreaServicio(IAreaRepositorio areaRepositorio) {
        this.areaRepositorio = areaRepositorio;
    }

    /* Sección: consulta de áreas */
    public List<Area> obtenerAreas() throws SQLException {
        return areaRepositorio.obtenerAreas();
    }

    /* Sección: registro de áreas */
    public ResultadoRegistroArea registrarArea(Area area) throws SQLException {
        String nombre = area.obtenerNombre() == null ? "" : area.obtenerNombre().trim();
        if (nombre.isEmpty()) {
            return ResultadoRegistroArea.NOMBRE_VACIO;
        }
        if (areaRepositorio.verificarSiExisteArea(nombre)) {
            return ResultadoRegistroArea.NOMBRE_DUPLICADO;
        }
        String descripcion = area.obtenerDescripcion() == null ? "" :
                area.obtenerDescripcion().trim();
        area.establecerNombre(nombre);
        area.establecerDescripcion(descripcion);
        areaRepositorio.registrarArea(area);
        return ResultadoRegistroArea.REGISTRADA;
    }
}
