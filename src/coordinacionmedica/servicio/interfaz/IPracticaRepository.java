/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Practica;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Mgg12
 */
public interface IPracticaRepository {

    public Map<Integer, Practica> consultarPracticasPorArea(int idArea) throws SQLException;

    public Map<Integer, Integer> consultarIdsAreaEstudiante(int idArea) throws SQLException;

    public void guardarCalificaciones(List<Practica> practicas) throws SQLException;
}
