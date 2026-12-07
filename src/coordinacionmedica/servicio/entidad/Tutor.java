package coordinacionmedica.servicio.entidad;

/**
 * @author andre
 */
public class Tutor {
    private int idTutor;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String especialidad;

    /* Sección: construcción de la entidad */
    public Tutor() {
    }

    public Tutor(int idTutor, String nombre, String apellidoPaterno,
            String apellidoMaterno, String especialidad) {
        this.idTutor = idTutor;
        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.especialidad = especialidad;
    }

    /* Sección: accesores de los datos */
    public int obtenerIdTutor() {
        return idTutor;
    }

    public void establecerIdTutor(int idTutor) {
        this.idTutor = idTutor;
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

    public String obtenerEspecialidad() {
        return especialidad;
    }

    public void establecerEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    /* Sección: nombre para mostrar en las tablas */
    public String obtenerNombreCompleto() {
        return nombre + " " + apellidoPaterno;
    }
}
