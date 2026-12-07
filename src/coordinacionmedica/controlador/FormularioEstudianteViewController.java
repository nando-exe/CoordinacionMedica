/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.EstudianteService;
import coordinacionmedica.servicio.interfaz.IObservadorEstudiante;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Persona;
import coordinacionmedica.utilidades.Utilidades;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author andre
 */
public class FormularioEstudianteViewController implements Initializable {
    private IObservadorEstudiante observador;
    private EstudianteService estudianteService;
    @FXML
    private TextField tfNombre;
    @FXML
    private TextField tfPaterno;
    @FXML
    private TextField tfMaterno;
    @FXML
    private TextField tfMatricula;
    @FXML
    private DatePicker dpFechaNacimiento;
    @FXML
    private RadioButton rbHombre;
    @FXML
    private ToggleGroup tgSexo;
    @FXML
    private TextField tfTelefono;
    @FXML
    private TextField tfAnioResidencia;
    @FXML
    private TextField tfContrasenia;


    @Override
    public void initialize(URL url, ResourceBundle rb) {
        estudianteService = new EstudianteService(new EstudianteDAO(), new UsuarioDAO());
    }

    public void recibirInformacion(IObservadorEstudiante observador){
        this.observador = observador;
    }

    @FXML
    private void handleBtnGuardarRegistro(ActionEvent event) {
        if(sonCamposVacios() && esMayorDeEdad() && esAnioResidenciaValido() && esTelefonoValido()){
            registrarEstudiante(event);
        }
    }

    private void registrarEstudiante(ActionEvent event){
        try{
            if(estudianteService.existeMatricula(tfMatricula.getText())){
                Utilidades.generarAlerta("Lo sentimos",
                        "El estudiante ya se encuentra registrado", Alert.AlertType.WARNING);
                return;
            }
            Estudiante estudiante = obtenerEstudianteFormulario();
            Estudiante estudianteRegistrado =
                    estudianteService.registrarEstudiante(tfContrasenia.getText(), estudiante);
            Utilidades.generarAlerta("Registro exitoso",
                    "Registro del estudiante exitoso", Alert.AlertType.INFORMATION);
            notificarRegistro(estudianteRegistrado);
            cerrarVentana(event);
        }catch(NumberFormatException ex){
            Utilidades.generarAlerta("Datos invalidos",
                    "El año de residencia debe ser un numero", Alert.AlertType.WARNING);
        }catch(SQLException ex){
            Utilidades.generarAlerta("Error",
                    "No se pudo registrar al estudiante", Alert.AlertType.ERROR);
        }
    }

    private Estudiante obtenerEstudianteFormulario(){
        Persona persona = new Persona();
        persona.setNombre(tfNombre.getText());
        persona.setApellidoPaterno(tfPaterno.getText());
        persona.setApellidoMaterno(tfMaterno.getText());

        Estudiante estudiante = new Estudiante();
        estudiante.setPersona(persona);
        estudiante.setMatricula(tfMatricula.getText());
        estudiante.setAnioResidencia(Integer.parseInt(tfAnioResidencia.getText()));
        estudiante.setFechaNacimiento(dpFechaNacimiento.getValue());
        estudiante.setSexo(rbHombre.isSelected() ? "MASCULINO" : "FEMENINO");
        estudiante.setTelefono(tfTelefono.getText());
        return estudiante;
    }

    private boolean sonCamposVacios(){
        boolean esValido = true;
        if(tfNombre.getText().isEmpty()){
            esValido = false;
        }
        if(tfPaterno.getText().isEmpty()){
            esValido = false;
        }
        if(tfMaterno.getText().isEmpty()){
            esValido = false;
        }
        if(tfMatricula.getText().isEmpty()){
            esValido = false;
        }
        if(dpFechaNacimiento.getValue() == null){
            esValido = false;
        }
        if(tgSexo.getSelectedToggle() == null){
            esValido = false;
        }
        if(tfTelefono.getText().isEmpty()){
            esValido = false;
        }
        if(tfAnioResidencia.getText().isEmpty()){
            esValido = false;
        }
        if(tfContrasenia.getText().isEmpty()){
            esValido = false;
        }
        if(!esValido){
            Utilidades.generarAlerta("Campos vacios",
                    "Todos los campos son obligatorios, por favor rellenalos",
                    Alert.AlertType.WARNING);
        }
        return esValido;
    }

    // manda la notificacion al observador para que se actualice
    private void notificarRegistro(Estudiante estudianteRegistrado){
        if(observador != null){
            observador.obtenerResultadosEstudiante(estudianteRegistrado);
        }
    }

    private void cerrarVentana(ActionEvent event){
        Stage escenario = (Stage) ((Node) event.getSource()).getScene().getWindow();
        escenario.close();
    }

    @FXML
    private void handleBtnCerrar(ActionEvent event) {
        cerrarVentana(event);
    }
    private boolean esMayorDeEdad(){
        LocalDate fechaNacimiento = dpFechaNacimiento.getValue();
        LocalDate fechaLimite = LocalDate.now().minusYears(18);
        if(fechaNacimiento.isAfter(fechaLimite)){
            Utilidades.generarAlerta("Fecha invalida", "El estudiante debe ser mayor a 18 años", Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private boolean esAnioResidenciaValido(){
        try{
            int anioResidencia = Integer.parseInt(tfAnioResidencia.getText());
            if(anioResidencia < 1 || anioResidencia > 4){
                Utilidades.generarAlerta("Datos invalidos",
                        "El año de residencia debe ser un numero del 1 al 4", Alert.AlertType.WARNING);
                return false;
            }
            return true;
        }catch(NumberFormatException ex){
            Utilidades.generarAlerta("Datos invalidos",
                    "El año de residencia debe ser un numero", Alert.AlertType.WARNING);
            return false;
        }
    }

    private boolean esTelefonoValido(){
        if(!tfTelefono.getText().matches("[0-9]{10}")){
            Utilidades.generarAlerta("Telefono invalido",
                    "El telefono debe tener 10 numeros, sin espacios ni guiones",
                    Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

}
