package coordinacionmedica.servicio.entidad;

/**
 * @author andre
 */
public class Personal {
    private int idPersonal;
    private int idPersona;
    private String correo;

    /* Sección: construcción de la entidad */
    public Personal() {
    }

    public Personal(int idPersonal, int idPersona, String correo) {
        this.idPersonal = idPersonal;
        this.idPersona = idPersona;
        this.correo = correo;
    }

    /* Sección: accesores de los datos */
    public int obtenerIdPersonal() {
        return idPersonal;
    }

    public void establecerIdPersonal(int idPersonal) {
        this.idPersonal = idPersonal;
    }

    public int obtenerIdPersona() {
        return idPersona;
    }

    public void establecerIdPersona(int idPersona) {
        this.idPersona = idPersona;
    }

    public String obtenerCorreo() {
        return correo;
    }

    public void establecerCorreo(String correo) {
        this.correo = correo;
    }
}
