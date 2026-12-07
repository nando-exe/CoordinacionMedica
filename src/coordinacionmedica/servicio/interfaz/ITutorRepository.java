/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Tutor;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author andre
 */
public interface ITutorRepository {
    public List <Tutor> obtenerTutores() throws SQLException;
}
