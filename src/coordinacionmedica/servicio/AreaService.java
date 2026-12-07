/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IAreaRepository;
import coordinacionmedica.servicio.pojo.Area;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author andre
 */
public class AreaService {
    private final IAreaRepository areaRepository;

    public AreaService(IAreaRepository areaRepository) {
        this.areaRepository = areaRepository;
    }

    public List<Area> obtenerAreas() throws SQLException {
        return areaRepository.obtenerAreas();
    }
}
