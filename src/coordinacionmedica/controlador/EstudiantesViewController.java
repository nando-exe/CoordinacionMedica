/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package coordinacionmedica.controlador;

import coordinacionmedica.CoordinacionMedica;
import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.EstudianteService;
import coordinacionmedica.servicio.interfaz.IObservadorEstudiante;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Personal;
import coordinacionmedica.servicio.pojo.Usuario;
import coordinacionmedica.servicio.pojo.enumeraciones.Rol;
import coordinacionmedica.servicio.sesion.Sesion;
import coordinacionmedica.utilidades.Utilidades;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author andre
 */
public class EstudiantesViewController implements Initializable, IObservadorEstudiante {
    private Estudiante estudiante;
    private Personal Personal;
    @FXML
    private TextField tftBuscarEstudiante;
    @FXML
    private Button btnBuscar;
    @FXML
    private TableView<Estudiante> tblEstudiantes;
    @FXML
    private TableColumn colIdEstudiante;
    @FXML
    private TableColumn colMatricula;
    @FXML
    private TableColumn ColNombre;
    @FXML
    private TableColumn ColPaterno;
    @FXML
    private TableColumn ColMaterno;
    @FXML
    private Label lblResultados;
    @FXML
    private Label lblNombre;
    @FXML
    private Label lblRol;
    private ObservableList <Estudiante> estudiantes;
    private EstudianteService estudianteService;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        estudianteService = new EstudianteService(new EstudianteDAO(), new UsuarioDAO());
        mostrarInformacionUsuario();
        configurarColumnasTabla();
        cargarEstudiantesTabla();
    }

    private void mostrarInformacionUsuario(){
        Usuario usuario = Sesion.getInstancia().getUsuario();
        lblNombre.setText(usuario.getPersona().getNombre() + " "
                + usuario.getPersona().getApellidoPaterno());
        if(usuario.getRol() == Rol.COORDINADORA){
            lblRol.setText("Coordinadora");
        }else{
            lblRol.setText("Personal");
        }
    }

    @FXML
    private void handleRegistroEstudiante(ActionEvent event) {
        irFormularioEstudiante();
    }
    private void configurarColumnasTabla(){
        colIdEstudiante.setCellValueFactory(new PropertyValueFactory("idEstudiante"));
        ColNombre.setCellValueFactory(new PropertyValueFactory("nombre"));
        ColPaterno.setCellValueFactory(new PropertyValueFactory("apellidoPaterno"));
        ColMaterno.setCellValueFactory(new PropertyValueFactory("apellidoMaterno"));
        colMatricula.setCellValueFactory(new PropertyValueFactory("matricula"));
    }
    
    private void cargarEstudiantesTabla(){
        try {
            estudiantes = FXCollections.observableArrayList();
            List <Estudiante> estudiantesBD = estudianteService.obtenerEstudiantes();
            estudiantes.addAll(estudiantesBD);
            tblEstudiantes.setItems(estudiantes);
            lblResultados.setText(estudiantes.size() + " resultados");
        } catch (SQLException ex) {
            Utilidades.generarAlerta("Error", "Error al mostrar la tabla", Alert.AlertType.ERROR);
        }
    }
    @Override
    public void obtenerResultadosEstudiante(Estudiante estudiante) {
        cargarEstudiantesTabla();
    }
    private void irFormularioEstudiante() {
        try {
            FXMLLoader loader = new FXMLLoader(
                CoordinacionMedica.class.getResource("vista/FormularioEstudianteView.fxml"));
            Parent vista = loader.load();
            FormularioEstudianteViewController controlador = loader.getController();
            controlador.recibirInformacion(this);
            Scene escena = new Scene(vista);
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Registrar estudiante");
            escenario.initOwner(tblEstudiantes.getScene().getWindow());
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
        } catch (IOException ex) {
            Utilidades.generarAlerta("Error",
                "Error al cargar el formulario de estudiante",
                Alert.AlertType.ERROR);
        }
    }
    private void buscarEstudiante(){
        try{
            String criterioBusqueda = tftBuscarEstudiante.getText();
            estudiantes = FXCollections.observableArrayList();
            List <Estudiante> estudiantesBD = estudianteService.buscarEstudiantes(criterioBusqueda);
            estudiantes.addAll(estudiantesBD);
            tblEstudiantes.setItems(estudiantes);
            lblResultados.setText(estudiantes.size() + " resultados");
        }catch(SQLException ex){
            Utilidades.generarAlerta("Error", "Error al realizar la busqueda del estudiante", Alert.AlertType.ERROR);
        }
    }
    @FXML
    private void handleBtnBuscar(ActionEvent event) {
        buscarEstudiante();
    }

    @FXML
    private void handleClicTablaEstudiante(MouseEvent event) {
        Estudiante estudianteSeleccion = tblEstudiantes.getSelectionModel().getSelectedItem();
        if(event.getClickCount() == 2 &&  estudianteSeleccion != null ){
            irDetallesEstudiante(estudianteSeleccion);
        }
    }
    private void irDetallesEstudiante(Estudiante estudianteSeleccion){
        try{
            FXMLLoader loader = new FXMLLoader(
            CoordinacionMedica.class.getResource("vista/DetallesEstudianteView.fxml"));
            Parent vista = loader.load();
            DetallesEstudianteViewController controlador = loader.getController();
            controlador.inicializarInformacion(estudianteSeleccion);
            Scene escena = new Scene (vista);
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Detalles del estudiante");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
        }catch(IOException ex){
            Utilidades.generarAlerta("Error", "Error al cargar los detalles del estudiante", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleCerrarSesion(MouseEvent event) {
        try{
            Sesion.getInstancia().cerrar();
            Parent vista = FXMLLoader.load(
                CoordinacionMedica.class.getResource("vista/AutenticacionView.fxml"));
            Scene escena = new Scene(vista);
            Stage escenario = (Stage) tblEstudiantes.getScene().getWindow();
            escenario.setScene(escena);
            escenario.setTitle("Inicio de sesion");
            escenario.show();
        }catch(IOException ex){
            Utilidades.generarAlerta("Error",
                "No se pudo cerrar la sesion", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleRegresar(MouseEvent event) {
        try{
            FXMLLoader loader = new FXMLLoader(
                CoordinacionMedica.class.getResource("vista/PrincipalView.fxml"));
            Parent vista = loader.load();
            PrincipalViewController controlador = loader.getController();
            controlador.inicializarInformacion(Sesion.getInstancia().getUsuario());
            Scene escena = new Scene(vista);
            Stage escenario = (Stage) tblEstudiantes.getScene().getWindow();
            escenario.setScene(escena);
            escenario.setTitle("Coordinacion Medica");
            escenario.show();
        }catch(IOException ex){
            Utilidades.generarAlerta("Error",
                "Error al cargar la ventana principal", Alert.AlertType.ERROR);
        }
    }
}
