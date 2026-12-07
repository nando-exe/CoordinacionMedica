/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package coordinacionmedica.controlador;

import coordinacionmedica.CoordinacionMedica;
import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.EstudianteService;
import coordinacionmedica.servicio.UsuarioService;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.utilidades.Utilidades;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author andre
 */
public class DetallesEstudianteViewController implements Initializable {
    private Estudiante estudiante;
    @FXML
    private TextField tfNombre;
    @FXML
    private TextField tfPaterno;
    @FXML
    private TextField tfMaterno;
    @FXML
    private TextField tdMatricula;
    @FXML
    private TextField tfFechaNaciiento;
    @FXML
    private TextField tfSexo;
    @FXML
    private TextField tfTelefono;
    @FXML
    private TextField tfTutor;
    @FXML
    private TextField tfArea;
    @FXML
    private TextField tfNombreUsuario;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    public void inicializarInformacion(Estudiante estudiante){
        this.estudiante = estudiante;
        // Se consulta la BD para no mostrar una copia desactualizada del estudiante
        recargarEstudiante();
    }
    private void mostrarInformacion(){
        tfNombre.setText(estudiante.getNombre());
        tfPaterno.setText(estudiante.getApellidoPaterno());
        tfMaterno.setText(estudiante.getApellidoMaterno());
        tdMatricula.setText(estudiante.getMatricula());
        tfFechaNaciiento.setText(estudiante.getFechaNacimiento().toString());
        tfSexo.setText(estudiante.getSexo());
        tfTelefono.setText(estudiante.getTelefono());
        
        if(estudiante.getTutor() != null){
        tfTutor.setText(estudiante.getTutor().getNombre() + " "
                + estudiante.getTutor().getApellidoPaterno());
        }else{
            tfTutor.setText("Sin asignar");
        }
        if(estudiante.getArea() != null){
            tfArea.setText(estudiante.getArea().getNombre());
        }else{
            tfArea.setText("Sin asignar");
        }

        try{
            UsuarioService usuarioService = new UsuarioService(new UsuarioDAO());
            String nombreUsuario = usuarioService.obtenerNombreUsuario(
                    estudiante.getPersona().getIdUsuario()).orElse("");
            tfNombreUsuario.setText(nombreUsuario);
        }catch(SQLException ex){
            Utilidades.generarAlerta("Error",
                "No se pudo obtener el nombre de usuario", Alert.AlertType.ERROR);
        } 
    }
    private void irAsignarArea(){
        try{
            FXMLLoader loader = new FXMLLoader(
            CoordinacionMedica.class.getResource("vista/AsignarAreaView.fxml"));
            Parent vista = loader.load();
            AsignarAreaViewController controlador = loader.getController();
            controlador.inicializarInformacion(estudiante);
            Scene escena = new Scene(vista);
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Asignar area");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
            recargarEstudiante();
        }catch(IOException ex){
            Utilidades.generarAlerta("Error",
                "Error al cargar la ventana de asignar area", Alert.AlertType.ERROR);
        }
    }
    private void irAsignarTutor(){
        try{
            FXMLLoader loader = new FXMLLoader(
            CoordinacionMedica.class.getResource("vista/AsignarTutorView.fxml"));
            Parent vista = loader.load();
            AsignarTutorViewController controlador = loader.getController();
            controlador.inicializarInformacion(estudiante);
            Scene escena = new Scene(vista);
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Asignar tutor");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
            recargarEstudiante();
        }catch(IOException ex){
            Utilidades.generarAlerta("Error",
                "Error al cargar la ventana de asignar tutor", Alert.AlertType.ERROR);
        }
    }
    
    private void irAsistenciaExtemporanea(){
        try{
            FXMLLoader loader = new FXMLLoader(
                CoordinacionMedica.class.getResource("vista/AsistenciaExtemporaneaView.fxml"));
            Parent vista = loader.load();
            AsistenciaExtemporaneaViewController controlador = loader.getController();
            controlador.inicializarInformacion(estudiante);
            Scene escena = new Scene(vista);
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Registrar asistencia extemporanea");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
        }catch(IOException ex){
            Utilidades.generarAlerta("Error",
                "Error al cargar la ventana de asistencia extemporanea", Alert.AlertType.ERROR);
        }
    }

    private void recargarEstudiante(){
        try{
            EstudianteService estudianteService = new EstudianteService(new EstudianteDAO(), new UsuarioDAO());
            Optional<Estudiante> estudianteActualizado =
                    estudianteService.obtenerEstudiante(estudiante.getIdEstudiante());
            if(estudianteActualizado.isPresent()){
                estudiante = estudianteActualizado.get();
            }
        }catch(SQLException ex){
            Utilidades.generarAlerta("Error",
                "No se pudo actualizar la informacion del estudiante", Alert.AlertType.ERROR);
        }
        mostrarInformacion();
    }

    @FXML
    private void handleBtnAsignarTutor(ActionEvent event) {
        irAsignarTutor();
    }

    @FXML
    private void handleBtnAsignarArea(ActionEvent event) {
        irAsignarArea();
    }

    @FXML
    private void handleBtnAsistenciaExtemporanea(ActionEvent event) {
        irAsistenciaExtemporanea();
    }
}
