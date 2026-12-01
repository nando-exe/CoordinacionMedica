/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IPersonalRepository;
import coordinacionmedica.servicio.pojo.Personal;
import java.sql.SQLException;
import java.util.Optional;

/**
 *
 * @author andre
 */
public class PersonalService {
    private final IPersonalRepository personalRepository;

    public PersonalService(IPersonalRepository personalRepository) {
        this.personalRepository = personalRepository;
    }

    public Optional<Personal> obtenerPorIdPersona(int idPersona) throws SQLException {
        return personalRepository.obtenerPorIdPersona(idPersona);
    }
}
