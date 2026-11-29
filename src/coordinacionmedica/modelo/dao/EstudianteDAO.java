/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.modelo.dao;

import coordinacionmedica.servicio.interfaz.IEstudianteRepository;
import coordinacionmedica.servicio.pojo.Estudiante;
import java.util.List;

/**
 *
 * @author andre
 */
public class EstudianteDAO implements IEstudianteRepository{

    @Override
    public List<Estudiante> obtenerEstudiantes() {
        return null;
    }

    @Override
    public List<Estudiante> buscarEstudiantes() {
        return null;
    }

    @Override
    public Estudiante obtenerEstudianteId() {
        return null;
    }

    @Override
    public boolean asignarArea() {
        return true;
    }

    @Override
    public boolean asignarTutor() {
        return true;
    }
    
    
}
