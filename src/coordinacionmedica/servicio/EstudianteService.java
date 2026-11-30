/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IEstudianteRepository;
import coordinacionmedica.servicio.pojo.Estudiante;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author andre
 */
public class EstudianteService {
    private final IEstudianteRepository estudianteRepository;

    public EstudianteService(IEstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    public Optional<Estudiante> obtenerEstudiante(int idEstudiante) throws SQLException {
        return estudianteRepository.obtenerEstudiante(idEstudiante);
    }

    public Optional<Estudiante> obtenerEstudiantePorIdPersona(int idPersona) throws SQLException {
        return estudianteRepository.obtenerEstudiantePorIdPersona(idPersona);
    }

    public boolean asignarTutor(int idEstudiante, int idTutor) throws SQLException {
        return estudianteRepository.asignarTutor(idEstudiante, idTutor);
    }

    public List<Estudiante> buscarEstudiantes(String criterio) throws SQLException {
        return estudianteRepository.buscarEstudiantes(criterio);
    }

    public boolean asignarArea(int idEstudiante, int idArea) throws SQLException {
        return estudianteRepository.asignarArea(idEstudiante, idArea);
    }
}
