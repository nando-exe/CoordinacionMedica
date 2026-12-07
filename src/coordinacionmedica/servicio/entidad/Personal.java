package coordinacionmedica.servicio.entidad;

/**
 * @author andre
 */
public class Personal {
    private int idPersonal;
    private int idPersona;
    private String correo;
    private String especialidad;
    private String numeroPersonal;

    /* Sección: construcción de la entidad */
    public Personal() {
    }

    public Personal(int idPersonal, int idPersona, String correo, String especialidad,
            String numeroPersonal) {
        this.idPersonal = idPersonal;
        this.idPersona = idPersona;
        this.correo = correo;
        this.especialidad = especialidad;
        this.numeroPersonal = numeroPersonal;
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

    public String obtenerEspecialidad() {
        return especialidad;
    }

    public void establecerEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String obtenerNumeroPersonal() {
        return numeroPersonal;
    }

    public void establecerNumeroPersonal(String numeroPersonal) {
        this.numeroPersonal = numeroPersonal;
    }
}
