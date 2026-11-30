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
    private int idPersona;
    private Integer idTutor;
    private String matricula;
    private int anioResidencia;
    private LocalDate fechaNacimiento;
    private String sexo;
    private String telefono;

    public Estudiante() {
    }

    public Estudiante(int idEstudiante, int idPersona, Integer idTutor, String matricula, int anioResidencia,
                      LocalDate fechaNacimiento, String sexo, String telefono) {
        this.idEstudiante = idEstudiante;
        this.idPersona = idPersona;
        this.idTutor = idTutor;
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

    public int getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(int idPersona) {
        this.idPersona = idPersona;
    }

    public Integer getIdTutor() {
        return idTutor;
    }

    public void setIdTutor(int idTutor) {
        this.idTutor = idTutor;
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
}
