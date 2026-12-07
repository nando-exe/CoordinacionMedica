package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.EstudianteServicio;
import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Usuario;
import coordinacionmedica.servicio.entidad.enumeracion.Rol;
import coordinacionmedica.servicio.interfaz.IObservadorEstudiante;
import coordinacionmedica.servicio.sesion.Sesion;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

/**
 * @author andre
 */
public class ConsultarEstudianteController implements Initializable, IObservadorEstudiante {

    private static final int CLICS_PARA_ABRIR = 2;

    private EstudianteServicio estudianteServicio;

    @FXML
    private TextField txtBuscarEstudiante;
    @FXML
    private TableView<Estudiante> tblEstudiantes;
    @FXML
    private TableColumn<Estudiante, String> colMatricula;
    @FXML
    private TableColumn<Estudiante, String> colNombre;
    @FXML
    private TableColumn<Estudiante, String> colApellidoPaterno;
    @FXML
    private TableColumn<Estudiante, String> colApellidoMaterno;
    @FXML
    private Label lblResultados;
    @FXML
    private Label lblNombre;
    @FXML
    private Label lblRol;
    @FXML
    private Label lblMenuAsignarCalificaciones;
    @FXML
    private Label lblMenuGenerarConstancia;
    @FXML
    private Label lblMenuValidarConstancia;
    @FXML
    private Label lblMenuGenerarEstadistica;
    @FXML
    private VBox vbxMenuGuardias;
    @FXML
    private VBox vbxMenuPersonal;

    /* Sección: inicialización y carga de estudiantes */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        estudianteServicio = new EstudianteServicio(new EstudianteDAO(), new UsuarioDAO());
        mostrarInformacionUsuario();
        configurarColumnas();
        cargarEstudiantes();
    }

    private void mostrarInformacionUsuario() {
        Usuario usuario = Sesion.obtenerInstancia().obtenerUsuario();
        lblNombre.setText(usuario.obtenerPersona().obtenerNombre() + " " +
                usuario.obtenerPersona().obtenerApellidoPaterno());
        boolean esCoordinadora = usuario.obtenerRol() == Rol.COORDINADORA;
        lblRol.setText(esCoordinadora ? "Coordinadora" : "Personal");
        /* Mismas reglas que el menu principal: estas opciones son solo de la Coordinadora */
        mostrarElemento(lblMenuAsignarCalificaciones, esCoordinadora);
        mostrarElemento(lblMenuGenerarConstancia, esCoordinadora);
        mostrarElemento(lblMenuValidarConstancia, esCoordinadora);
        mostrarElemento(lblMenuGenerarEstadistica, esCoordinadora);
        mostrarElemento(vbxMenuGuardias, esCoordinadora);
        mostrarElemento(vbxMenuPersonal, esCoordinadora);
    }

    private void mostrarElemento(Node elemento, boolean esVisible) {
        elemento.setVisible(esVisible);
        elemento.setManaged(esVisible);
    }

    private void configurarColumnas() {
        colMatricula.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerMatricula()));
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerNombre()));
        colApellidoPaterno.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerApellidoPaterno()));
        colApellidoMaterno.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerApellidoMaterno()));
    }

    private void cargarEstudiantes() {
        try {
            mostrarEstudiantes(estudianteServicio.obtenerEstudiantes());
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "Error al recuperar datos del estudiante",
                    Alert.AlertType.ERROR);
        }
    }

    private void mostrarEstudiantes(List<Estudiante> estudiantes) {
        tblEstudiantes.setItems(FXCollections.observableArrayList(estudiantes));
        lblResultados.setText(estudiantes.size() + " resultados");
    }

    /* Sección: búsqueda de estudiantes */
    @FXML
    private void buscarEstudiante(ActionEvent evento) {
        try {
            List<Estudiante> estudiantes = estudianteServicio.buscarEstudiantes(
                    txtBuscarEstudiante.getText());
            mostrarEstudiantes(estudiantes);
            /* FA05: el estudiante buscado no esta registrado */
            if (estudiantes.isEmpty()) {
                Utilidad.generarAlerta("Sin resultados",
                        "No se encontró los datos del estudiante. Si los datos están bien, " +
                        "registre al estudiante", Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "Error al recuperar datos del estudiante",
                    Alert.AlertType.ERROR);
        }
    }

    /* Sección: navegación al detalle y al registro */
    @FXML
    private void seleccionarEstudiante(MouseEvent evento) {
        if (evento.getClickCount() == CLICS_PARA_ABRIR) {
            abrirDetalleSeleccionado();
        }
    }

    private void abrirDetalleSeleccionado() {
        Estudiante estudiante = tblEstudiantes.getSelectionModel().getSelectedItem();
        if (estudiante == null) {
            Utilidad.generarAlerta("Selecciona un estudiante",
                    "Selecciona un estudiante de la tabla para ver sus detalles",
                    Alert.AlertType.WARNING);
            return;
        }
        try {
            FXMLLoader cargador = Navegador.cargarVista("DetalleEstudianteView");
            DetalleEstudianteController controlador = cargador.getController();
            controlador.inicializarInformacion(estudiante);
            Navegador.mostrarVentana(cargador, "Detalles del estudiante", tblEstudiantes);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "Error al cargar los detalles del estudiante",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void abrirRegistrarEstudiante(ActionEvent evento) {
        abrirFormularioEstudiante();
    }

    private void abrirFormularioEstudiante() {
        try {
            FXMLLoader cargador = Navegador.cargarVista("FormularioEstudianteView");
            FormularioEstudianteController controlador = cargador.getController();
            controlador.recibirObservador(this);
            Navegador.mostrarVentana(cargador, "Registrar estudiante", tblEstudiantes);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "Error al cargar el formulario de estudiante",
                    Alert.AlertType.ERROR);
        }
    }

    /* Sección: actualización de la lista */
    @Override
    public void obtenerResultadosEstudiante(Estudiante estudiante) {
        cargarEstudiantes();
    }

    /* Sección: regresar, cerrar sesión y menú lateral */
    @FXML
    private void irInicio(MouseEvent evento) {
        NavegacionSecciones.irPrincipal(tblEstudiantes);
    }

    @FXML
    private void cerrarSesion(MouseEvent evento) {
        NavegacionSecciones.cerrarSesion(tblEstudiantes);
    }

    @FXML
    private void menuRegistrarEstudiante(MouseEvent evento) {
        abrirFormularioEstudiante();
    }

    @FXML
    private void menuRegistrarArea(MouseEvent evento) {
        NavegacionSecciones.abrirVentana("RegistrarAreaView", "Registrar área", tblEstudiantes);
    }

    @FXML
    private void menuAsignarCalificaciones(MouseEvent evento) {
        NavegacionSecciones.abrirVentana("AsignarCalificacionesView", "Asignar calificaciones",
                tblEstudiantes);
    }

    @FXML
    private void menuGenerarConstancia(MouseEvent evento) {
        NavegacionSecciones.abrirVentana("GenerarConstanciaView", "Generar constancias",
                tblEstudiantes);
    }

    @FXML
    private void menuValidarConstancia(MouseEvent evento) {
        NavegacionSecciones.abrirValidarConstancias(tblEstudiantes);
    }

    @FXML
    private void menuGenerarEstadistica(MouseEvent evento) {
        NavegacionSecciones.abrirVentana("GenerarEstadisticaView", "Generar estadísticas",
                tblEstudiantes);
    }

    @FXML
    private void menuActualizarCurso(MouseEvent evento) {
        NavegacionSecciones.abrirVentana("ActualizarCursoView", "Actualizar curso",
                tblEstudiantes);
    }

    @FXML
    private void menuAsignarCurso(MouseEvent evento) {
        NavegacionSecciones.abrirVentana("AsignarCursoView", "Asignar curso a estudiantes",
                tblEstudiantes);
    }

    @FXML
    private void menuEliminarCurso(MouseEvent evento) {
        NavegacionSecciones.abrirVentana("EliminarCursoView", "Dar de baja curso",
                tblEstudiantes);
    }

    @FXML
    private void menuRegistrarGuardia(MouseEvent evento) {
        NavegacionSecciones.abrirVentana("GestionarGuardiaView", "Registrar guardia",
                tblEstudiantes);
    }

    @FXML
    private void menuGestionarGuardia(MouseEvent evento) {
        NavegacionSecciones.abrirGestionarGuardias(tblEstudiantes);
    }

    @FXML
    private void menuRegistrarPersonal(MouseEvent evento) {
        NavegacionSecciones.abrirVentana("GestionarPersonalView", "Registrar personal",
                tblEstudiantes);
    }

    @FXML
    private void menuGestionarPersonal(MouseEvent evento) {
        NavegacionSecciones.abrirGestionarPersonal(tblEstudiantes);
    }
}
