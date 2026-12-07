package coordinacionmedica.servicio.entidad;

/**
 * @author andre
 */
public class Persona {
    private int idPersona;
    private int idUsuario;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;

    /* Sección: construcción de la entidad */
    public Persona() {
    }

    public Persona(int idPersona, int idUsuario, String nombre, String apellidoPaterno,
            String apellidoMaterno) {
        this.idPersona = idPersona;
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
    }

    /* Sección: accesores de los datos */
    public int obtenerIdPersona() {
        return idPersona;
    }

    public void establecerIdPersona(int idPersona) {
        this.idPersona = idPersona;
    }

    public int obtenerIdUsuario() {
        return idUsuario;
    }

    public void establecerIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String obtenerNombre() {
        return nombre;
    }

    public void establecerNombre(String nombre) {
        this.nombre = nombre;
    }

    public String obtenerApellidoPaterno() {
        return apellidoPaterno;
    }

    public void establecerApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String obtenerApellidoMaterno() {
        return apellidoMaterno;
    }

    public void establecerApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }
}
