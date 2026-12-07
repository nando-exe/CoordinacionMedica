package coordinacionmedica.servicio.entidad;

import coordinacionmedica.servicio.entidad.enumeracion.Rol;

/**
 * @author andre
 */
public class Usuario {
    private int idUsuario;
    private String nombreUsuario;
    private String contrasenia;
    private Rol rol;
    private boolean estaActivo;
    private Persona persona;

    /* Sección: construcción de la entidad */
    public Usuario() {
    }

    public Usuario(int idUsuario, String nombreUsuario, String contrasenia, Rol rol,
            boolean estaActivo, Persona persona) {
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.contrasenia = contrasenia;
        this.rol = rol;
        this.estaActivo = estaActivo;
        this.persona = persona;
    }

    /* Sección: accesores de los datos */
    public int obtenerIdUsuario() {
        return idUsuario;
    }

    public void establecerIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String obtenerNombreUsuario() {
        return nombreUsuario;
    }

    public void establecerNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String obtenerContrasenia() {
        return contrasenia;
    }

    public void establecerContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
    }

    public Rol obtenerRol() {
        return rol;
    }

    public void establecerRol(Rol rol) {
        this.rol = rol;
    }

    public boolean obtenerEstaActivo() {
        return estaActivo;
    }

    public void establecerEstaActivo(boolean estaActivo) {
        this.estaActivo = estaActivo;
    }

    public Persona obtenerPersona() {
        return persona;
    }

    public void establecerPersona(Persona persona) {
        this.persona = persona;
    }
}
