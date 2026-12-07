/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.AsignacionDAO;
import coordinacionmedica.modelo.dao.AsistenciaDAO;
import coordinacionmedica.servicio.AsistenciaService;
import coordinacionmedica.servicio.pojo.Asignacion;
import coordinacionmedica.servicio.pojo.Asistencia;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.sesion.Sesion;
import coordinacionmedica.utilidades.Utilidades;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author andre
 */
public class AsistenciaExtemporaneaViewController implements Initializable {
    private Estudiante estudiante;
    private AsistenciaService asistenciaService;
    @FXML
    private TextField tfEstudiante;
    @FXML
    private TextField tfMatricula;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private TextField tfHoraEntrada;
    @FXML
    private TextField tfHoraSalida;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        asistenciaService = new AsistenciaService(new AsistenciaDAO(), new AsignacionDAO());
    }

    public void inicializarInformacion(Estudiante estudiante){
        this.estudiante = estudiante;
        mostrarInformacion();
    }

    private void mostrarInformacion(){
        tfEstudiante.setText(estudiante.getNombre() + " " + estudiante.getApellidoPaterno()
                + " " + estudiante.getApellidoMaterno());
        tfMatricula.setText(estudiante.getMatricula());
    }

    @FXML
    private void handleBtnGuardar(ActionEvent event) {
        if(sonCamposVacios()){
            registrarAsistencia();
        }
    }

    @FXML
    private void handleBtnCancelar(ActionEvent event) {
        cerrarVentana();
    }

    private boolean sonCamposVacios(){
        boolean esValido = true;
        if(dpFecha.getValue() == null){
            esValido = false;
        }
        if(tfHoraEntrada.getText().isEmpty()){
            esValido = false;
        }
        if(tfHoraSalida.getText().isEmpty()){
            esValido = false;
        }
        if(!esValido){
            Utilidades.generarAlerta("Campos vacios",
                    "Existen campos vacios, por favor rellenalos",
                    Alert.AlertType.WARNING);
        }
        return esValido;
    }

    private void registrarAsistencia(){
        try{
            LocalDate fecha = dpFecha.getValue();
            LocalTime horaEntrada = LocalTime.parse(tfHoraEntrada.getText());
            LocalTime horaSalida = LocalTime.parse(tfHoraSalida.getText());
            if(!fecha.isBefore(LocalDate.now())){
                Utilidades.generarAlerta("Fecha invalida",
                    "La fecha debe ser anterior al dia de hoy", Alert.AlertType.WARNING);
                return;
            }
            if(!horaSalida.isAfter(horaEntrada)){
                Utilidades.generarAlerta("Horas invalidas",
                    "La hora de salida debe ser posterior a la hora de entrada",
                    Alert.AlertType.WARNING);
                return;
            }
            Optional<Asignacion> asignacion =
                asistenciaService.obtenerAsignacionActiva(estudiante.getIdEstudiante(), fecha);
            if(!asignacion.isPresent()
                    || !asistenciaService.obtenerHorarioDelDia(asignacion.get(), fecha).isPresent()){
                Utilidades.generarAlerta("Sin horario",
                    "El estudiante no tiene horario asignado en la fecha seleccionada",
                    Alert.AlertType.WARNING);
                return;
            }
            Optional<Asistencia> existente =
                asistenciaService.obtenerAsistencia(asignacion.get().getIdAsignacion(), fecha);
            if(existente.isPresent() && !asistenciaService.esModificable(existente.get())){
                Utilidades.generarAlerta("Registro duplicado",
                    "El estudiante ya cuenta con un registro de ese movimiento en la fecha seleccionada",
                    Alert.AlertType.WARNING);
                return;
            }
            int idSupervisor = Sesion.getInstancia().getPersonal().getIdPersonal();
            if(asistenciaService.registrarExtemporanea(estudiante.getIdEstudiante(), fecha,
                    horaEntrada, horaSalida, idSupervisor)){
                Utilidades.generarAlerta("Registro exitoso",
                    "Asistencia extemporanea registrada correctamente",
                    Alert.AlertType.INFORMATION);
                cerrarVentana();
            }else{
                Utilidades.generarAlerta("Error",
                    "Error al registrar la asistencia extemporanea", Alert.AlertType.ERROR);
            }
        }catch(DateTimeParseException ex){
            Utilidades.generarAlerta("Formato incorrecto",
                "Escribe las horas con el formato HH:mm, por ejemplo 09:00",
                Alert.AlertType.WARNING);
        }catch(SQLException ex){
            Utilidades.generarAlerta("Error",
                "Error al registrar la asistencia extemporanea", Alert.AlertType.ERROR);
        }
    }

    private void cerrarVentana(){
        Stage escenario = (Stage) tfEstudiante.getScene().getWindow();
        escenario.close();
    }
}
