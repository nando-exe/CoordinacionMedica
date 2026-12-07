/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.ITutorRepository;
import coordinacionmedica.servicio.pojo.Tutor;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author andre
 */
public class TutorService {
    private final ITutorRepository tutorRepository;

    public TutorService(ITutorRepository tutorRepository) {
        this.tutorRepository = tutorRepository;
    }

    public List<Tutor> obtenerTutores() throws SQLException {
        return tutorRepository.obtenerTutores();
    }
}
