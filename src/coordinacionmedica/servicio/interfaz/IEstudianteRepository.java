/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Estudiante;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author andre
 */
public interface IEstudianteRepository {
     
    public Optional<Estudiante> obtenerEstudiante(int idEstudiante) throws SQLException;

    public Optional<Estudiante> obtenerEstudiantePorIdPersona(int idPersona) throws SQLException;

    public boolean asignarTutor(int idEstudiante, int idTutor) throws SQLException;

    public List<Estudiante> buscarEstudiantes(String criterio) throws SQLException;

    public boolean asignarArea(int idEstudiante, int idArea) throws SQLException;
}

