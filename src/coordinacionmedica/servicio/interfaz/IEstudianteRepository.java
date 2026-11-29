/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Estudiante;
import java.util.List;

/**
 *
 * @author andre
 */
public interface IEstudianteRepository {
    
    public List <Estudiante> obtenerEstudiantes();
    
    public List <Estudiante> buscarEstudiantes();
    
    public  Estudiante obtenerEstudianteId();
    
    public boolean asignarArea();
    
    public boolean asignarTutor();
}

