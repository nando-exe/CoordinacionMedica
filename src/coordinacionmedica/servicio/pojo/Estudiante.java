/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio.pojo;

import java.time.LocalDate;

/**
 *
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

    public Estudiante() {
    }

    public Estudiante(int idEstudiante, Persona persona, Tutor tutor, Area area, String matricula, int anioResidencia,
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

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public Persona getPersona() {
        return persona;
    }

    public void setPersona(Persona persona) {
        this.persona = persona;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public void setTutor(Tutor tutor) {
        this.tutor = tutor;
    }

    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public int getAnioResidencia() {
        return anioResidencia;
    }

    public void setAnioResidencia(int anioResidencia) {
        this.anioResidencia = anioResidencia;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    // Para mostrar los datos de la persona en la tabla con PropertyValueFactory

    public String getNombre() {
        return persona.getNombre();
    }

    public String getApellidoPaterno() {
        return persona.getApellidoPaterno();
    }

    public String getApellidoMaterno() {
        return persona.getApellidoMaterno();
    }
}
