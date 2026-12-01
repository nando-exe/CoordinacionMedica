/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Personal;
import java.sql.SQLException;
import java.util.Optional;

/**
 *
 * @author andre
 */
public interface IPersonalRepository {

    public Optional<Personal> obtenerPorIdPersona(int idPersona) throws SQLException;
}
