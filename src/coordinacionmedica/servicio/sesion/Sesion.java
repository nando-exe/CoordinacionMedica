package coordinacionmedica.servicio.sesion;

import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Personal;
import coordinacionmedica.servicio.entidad.Usuario;

/**
 * @author andre
 */
public final class Sesion {

    private static Sesion instancia;

    private Usuario usuario;
    private Estudiante estudiante;
    private Personal personal;

    private Sesion() {
    }

    /* Sección: instancia única de la sesión */
    public static synchronized Sesion obtenerInstancia() {
        if (instancia == null) {
            instancia = new Sesion();
        }
        return instancia;
    }

    /* Sección: inicio y cierre de sesión */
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

    /* Sección: datos de la sesión activa */
    public boolean verificarSiHaySesionActiva() {
        return usuario != null;
    }

    public Usuario obtenerUsuario() {
        return usuario;
    }

    public Estudiante obtenerEstudiante() {
        return estudiante;
    }

    public Personal obtenerPersonal() {
        return personal;
    }
}
