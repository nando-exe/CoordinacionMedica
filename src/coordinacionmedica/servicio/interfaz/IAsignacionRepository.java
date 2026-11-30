/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Asignacion;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

/**
 *
 * @author andre
 */
public interface IAsignacionRepository {

    public Optional<Asignacion> obtenerAsignacionActiva(int idEstudiante, LocalDate fecha) throws SQLException;
}
