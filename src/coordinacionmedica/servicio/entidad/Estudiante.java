package coordinacionmedica.servicio.entidad;

import java.time.LocalDate;

/**
 * @author andre
 */
public class Estudiante {
    private int idEstudiante;
    private Persona persona;
    private Tutor tutor;
    private Area area;
    private String matricula;
    private int anioResidencia;
    private LocalDate fechaNacimiento;
    private String sexo;
    private String telefono;

    /* Sección: construcción de la entidad */
    public Estudiante() {
    }

    public Estudiante(int idEstudiante, Persona persona, Tutor tutor, Area area, String matricula,
            int anioResidencia,
            LocalDate fechaNacimiento, String sexo, String telefono) {
        this.idEstudiante = idEstudiante;
        this.persona = persona;
        this.tutor = tutor;
        this.area = area;
        this.matricula = matricula;
        this.anioResidencia = anioResidencia;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo = sexo;
        this.telefono = telefono;
    }

    /* Sección: accesores de los datos */
    public int obtenerIdEstudiante() {
        return idEstudiante;
    }

    public void establecerIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public Persona obtenerPersona() {
        return persona;
    }

    public void establecerPersona(Persona persona) {
        this.persona = persona;
    }

    public Tutor obtenerTutor() {
        return tutor;
    }

    public void establecerTutor(Tutor tutor) {
        this.tutor = tutor;
    }

    public Area obtenerArea() {
        return area;
    }

    public void establecerArea(Area area) {
        this.area = area;
    }

    public String obtenerMatricula() {
        return matricula;
    }

    public void establecerMatricula(String matricula) {
        this.matricula = matricula;
    }

    public int obtenerAnioResidencia() {
        return anioResidencia;
    }

    public void establecerAnioResidencia(int anioResidencia) {
        this.anioResidencia = anioResidencia;
    }

    public LocalDate obtenerFechaNacimiento() {
        return fechaNacimiento;
    }

    public void establecerFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String obtenerSexo() {
        return sexo;
    }

    public void establecerSexo(String sexo) {
        this.sexo = sexo;
    }

    public String obtenerTelefono() {
        return telefono;
    }

    public void establecerTelefono(String telefono) {
        this.telefono = telefono;
    }

    /* Sección: accesos directos a la persona */
    // Accesos directos a los datos de la persona, para mostrarlos en las tablas
    public String obtenerNombre() {
        return persona.obtenerNombre();
    }

    public String obtenerApellidoPaterno() {
        return persona.obtenerApellidoPaterno();
    }

    public String obtenerApellidoMaterno() {
        return persona.obtenerApellidoMaterno();
    }
}
