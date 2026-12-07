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
import coordinacionmedica.servicio.pojo.Horario;
import coordinacionmedica.servicio.sesion.Sesion;
import coordinacionmedica.utilidades.Utilidades;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author andre
 */
public class RegistrarAsistenciaViewController implements Initializable {
    private AsistenciaService asistenciaService;
    private Estudiante estudiante;
    private Asignacion asignacion;
    private Horario horario;
    private ObservableList<Asistencia> asistencias;
    @FXML
    private Label lblFecha;
    @FXML
    private Label lblHorario;
    @FXML
    private TableView<Asistencia> tblAsistencias;
    @FXML
    private TableColumn colFecha;
    @FXML
    private TableColumn colEntrada;
    @FXML
    private TableColumn colSalida;
    @FXML
    private TableColumn colEstado;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        asistenciaService = new AsistenciaService(new AsistenciaDAO(), new AsignacionDAO());
        estudiante = Sesion.getInstancia().getEstudiante();
        configurarColumnasTabla();
        cargarInformacion();
    }

    private void configurarColumnasTabla(){
        colFecha.setCellValueFactory(new PropertyValueFactory("fecha"));
        colEntrada.setCellValueFactory(new PropertyValueFactory("horaEntrada"));
        colSalida.setCellValueFactory(new PropertyValueFactory("horaSalida"));
        colEstado.setCellValueFactory(new PropertyValueFactory("estado"));
    }

    private void cargarInformacion(){
        LocalDate hoy = LocalDate.now();
        lblFecha.setText("Fecha: " + hoy);
        try{
            Optional<Asignacion> asignacionActiva =
                asistenciaService.obtenerAsignacionActiva(estudiante.getIdEstudiante(), hoy);
            if(!asignacionActiva.isPresent()){
                lblHorario.setText("No tienes un horario asignado");
                return;
            }
            asignacion = asignacionActiva.get();
            Optional<Horario> horarioHoy = asistenciaService.obtenerHorarioDelDia(asignacion, hoy);
            if(horarioHoy.isPresent()){
                horario = horarioHoy.get();
                lblHorario.setText("Horario de hoy: " + horario.getHoraEntrada()
                        + " - " + horario.getHoraSalida());
            }else{
                lblHorario.setText("No tienes horario el dia de hoy");
            }
            cargarAsistenciasTabla();
        }catch(SQLException ex){
            Utilidades.generarAlerta("Error",
                "Error en la conexion de la base de datos", Alert.AlertType.ERROR);
        }
    }

    private void cargarAsistenciasTabla() throws SQLException {
        List<Asistencia> lista = asistenciaService.obtenerAsistencias(asignacion.getIdAsignacion());
        asistencias = FXCollections.observableArrayList(lista);
        tblAsistencias.setItems(asistencias);
    }

    @FXML
    private void handleBtnRegistrarEntrada(ActionEvent event) {
        registrarEntrada();
    }

    @FXML
    private void handleBtnRegistrarSalida(ActionEvent event) {
        registrarSalida();
    }

    @FXML
    private void handleBtnRegresar(ActionEvent event) {
        cerrarVentana();
    }

    private void registrarEntrada(){
        if(horario == null){
            Utilidades.generarAlerta("Sin horario",
                "No tienes horario asignado para el dia de hoy", Alert.AlertType.WARNING);
            return;
        }
        try{
            LocalDate hoy = LocalDate.now();
            if(asistenciaService.obtenerAsistencia(asignacion.getIdAsignacion(), hoy).isPresent()){
                Utilidades.generarAlerta("Registro duplicado",
                    "Solo puedes hacer un registro de entrada y uno de salida por dia",
                    Alert.AlertType.WARNING);
                return;
            }
            LocalTime hora = LocalTime.now().withNano(0);
            if(asistenciaService.registrarEntrada(estudiante.getIdEstudiante())){
                String mensaje = "Registro exitoso. Hora registrada: " + hora;
                if(!asistenciaService.esEntradaATiempo(hora, horario)){
                    mensaje = "Registro fuera de horario, quedara marcado para revision. "
                            + "Hora registrada: " + hora;
                }
                Utilidades.generarAlerta("Entrada registrada", mensaje, Alert.AlertType.INFORMATION);
                cargarAsistenciasTabla();
            }else{
                Utilidades.generarAlerta("Error",
                    "No se pudo registrar la entrada", Alert.AlertType.ERROR);
            }
        }catch(SQLException ex){
            Utilidades.generarAlerta("Error",
                "Error en la conexion de la base de datos al registrar movimiento",
                Alert.AlertType.ERROR);
        }
    }

    private void registrarSalida(){
        if(horario == null){
            Utilidades.generarAlerta("Sin horario",
                "No tienes horario asignado para el dia de hoy", Alert.AlertType.WARNING);
            return;
        }
        try{
            LocalDate hoy = LocalDate.now();
            LocalTime hora = LocalTime.now().withNano(0);
            Optional<Asistencia> asistencia =
                asistenciaService.obtenerAsistencia(asignacion.getIdAsignacion(), hoy);
            if(!asistencia.isPresent()){
                Utilidades.generarAlerta("Sin entrada",
                    "No se encontro un registro de entrada previo", Alert.AlertType.WARNING);
                return;
            }
            if(asistencia.get().getHoraSalida() != null){
                Utilidades.generarAlerta("Registro duplicado",
                    "Solo puedes hacer un registro de entrada y uno de salida por dia",
                    Alert.AlertType.WARNING);
                return;
            }
            if(!asistenciaService.esHoraDeSalida(hora, horario)){
                Utilidades.generarAlerta("Aun no es hora",
                    "Tu hora de salida es a las " + horario.getHoraSalida(),
                    Alert.AlertType.WARNING);
                return;
            }
            if(asistenciaService.registrarSalida(estudiante.getIdEstudiante())){
                String mensaje = "Registro exitoso. Hora registrada: " + hora;
                if(!asistenciaService.esEntradaATiempo(asistencia.get().getHoraEntrada(), horario)){
                    mensaje = "Registro fuera de horario, quedara marcado para revision. "
                            + "Hora registrada: " + hora;
                }
                Utilidades.generarAlerta("Salida registrada", mensaje, Alert.AlertType.INFORMATION);
                cargarAsistenciasTabla();
            }else{
                Utilidades.generarAlerta("Error",
                    "No se pudo registrar la salida", Alert.AlertType.ERROR);
            }
        }catch(SQLException ex){
            Utilidades.generarAlerta("Error",
                "Error en la conexion de la base de datos al registrar movimiento",
                Alert.AlertType.ERROR);
        }
    }

    private void cerrarVentana(){
        Stage escenario = (Stage) tblAsistencias.getScene().getWindow();
        escenario.close();
    }
}
