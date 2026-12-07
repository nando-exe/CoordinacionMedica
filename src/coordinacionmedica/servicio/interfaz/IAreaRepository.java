/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Area;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author andre
 */
public interface IAreaRepository {
<<<<<<< HEAD

    public List<Area> obtenerAreas();

    public List<Area> consultarAreas() throws SQLException;

    public boolean existeNombreArea(String nombre) throws SQLException;

    public void registrarArea(Area area) throws SQLException;
=======
    public List <Area> obtenerAreas() throws SQLException;
>>>>>>> main
}
