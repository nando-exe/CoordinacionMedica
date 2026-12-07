package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.Area;
import java.sql.SQLException;
import java.util.List;

/**
 * @author andre
 */
public interface IAreaRepositorio {

    /* Sección: consulta y registro de áreas */
    public List<Area> obtenerAreas() throws SQLException;

    public boolean verificarSiExisteArea(String nombre) throws SQLException;

    public void registrarArea(Area area) throws SQLException;
}
