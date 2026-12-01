/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Usuario;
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

    /**
     * Registra en una sola transaccion el usuario, la persona y el estudiante.
     * Si cualquiera falla, no se guarda nada.
     *
     * @param usuario con nombreUsuario, contrasenia ya cifrada, rol y estaActivo
     * @param estudiante con su persona y sus datos propios
     * @return el mismo estudiante con los ids generados (idEstudiante,
     *         persona.idPersona y persona.idUsuario)
     */
    public Estudiante registrarEstudiante(Usuario usuario, Estudiante estudiante) throws SQLException;

    public boolean existeMatricula(String matricula) throws SQLException;
}

