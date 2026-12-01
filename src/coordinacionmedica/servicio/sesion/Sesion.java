/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio.sesion;

import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Personal;
import coordinacionmedica.servicio.pojo.Usuario;

/**
 * 
 *
 * @author andre
 */
public final class Sesion {

    private static Sesion instancia;

    private Usuario usuario;          
    private Estudiante estudiante;    
    private Personal personal;        

    private Sesion() {
    }

    public static synchronized Sesion getInstancia() {
        if (instancia == null) {
            instancia = new Sesion();
        }
        return instancia;
    }

    public void iniciar(Usuario usuario, Estudiante estudiante, Personal personal) {
        this.usuario = usuario;
        this.estudiante = estudiante;
        this.personal = personal;
    }

    public void cerrar() {
        this.usuario = null;
        this.estudiante = null;
        this.personal = null;
    }

    public boolean haySesionActiva() {
        return usuario != null;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public Personal getPersonal() {
        return personal;
    }
}
