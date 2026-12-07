package coordinacionmedica.controlador;

import coordinacionmedica.modelo.correo.CorreoSimulado;
import coordinacionmedica.modelo.dao.IntegrantePersonalDAO;
import coordinacionmedica.servicio.PersonalServicio;
import coordinacionmedica.servicio.entidad.IntegrantePersonal;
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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

/**
 * @author yajseel
 */
public class ListadoPersonalController implements Initializable {

    @FXML
    private TableView<IntegrantePersonal> tblPersonal;
    @FXML
    private TableColumn<IntegrantePersonal, String> colNombre;
    @FXML
    private TableColumn<IntegrantePersonal, String> colCorreo;
    @FXML
    private TableColumn<IntegrantePersonal, String> colRol;
    @FXML
    private TableColumn<IntegrantePersonal, String> colEspecialidad;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnCerrar;

    private PersonalServicio personalServicio;
    private String nombreUsuarioEnSesion;
    private boolean hayPersonalParaMostrar;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        // El correo es simulado; para enviar correos reales solo se cambia CorreoSimulado
        personalServicio = new PersonalServicio(new IntegrantePersonalDAO(), new CorreoSimulado());
        configurarColumnas();
        cargarPersonal();
    }

    // Se necesita la cuenta en sesion para impedir que la Coordinadora
    // se de de baja a si misma
    public void inicializarSesion(String nombreUsuarioEnSesion) {
        this.nombreUsuarioEnSesion = nombreUsuarioEnSesion;
    }

    // Se consulta antes de mostrar la ventana para no abrir un listado vacio;
    // el aviso ya se dio al cargar
    public boolean verificarSiHayPersonalParaMostrar() {
        return hayPersonalParaMostrar;
    }

    /* Sección: acciones de los botones */
    @FXML
    private void editarPersonal(ActionEvent evento) {
        IntegrantePersonal seleccionado = tblPersonal.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Utilidad.generarAlerta("Selección requerida",
                    "Selecciona a un integrante del personal para editarlo.",
                    Alert.AlertType.WARNING);
            return;
        }
        abrirFormularioDeEdicion(seleccionado);
        recargarPersonal();
    }

    @FXML
    private void cerrarListado(ActionEvent evento) {
        cerrarVentana();
    }

    private void abrirFormularioDeEdicion(IntegrantePersonal personal) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("GestionarPersonalView");
            GestionarPersonalController controlador = cargador.getController();
            controlador.inicializarEdicion(personal, nombreUsuarioEnSesion);
            Navegador.mostrarVentana(cargador, "Editar personal", tblPersonal);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo abrir la pantalla de edición.",
                    Alert.AlertType.ERROR);
        }
    }

    /* Sección: carga del listado de personal */
    // Despues de editar o dar de baja, el listado se refresca y puede quedar vacio
    private void recargarPersonal() {
        cargarPersonal();
        if (!hayPersonalParaMostrar) {
            cerrarVentana();
        }
    }

    private void cargarPersonal() {
        hayPersonalParaMostrar = false;
        try {
            List<IntegrantePersonal> personalActivo = personalServicio.obtenerPersonalActivo();
            tblPersonal.setItems(FXCollections.observableArrayList(personalActivo));
            hayPersonalParaMostrar = !personalActivo.isEmpty();
            if (!hayPersonalParaMostrar) {
                Utilidad.generarAlerta("Gestión de personal", "No hay personal activo",
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error",
                    "Error de base de datos. No se pudo consultar el listado de personal.",
                    Alert.AlertType.ERROR);
        }
    }

    private void configurarColumnas() {
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(
                armarNombreCompleto(celda.getValue())));
        colCorreo.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerCorreo()));
        colRol.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerRol().toString()));
        colEspecialidad.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerEspecialidad()));
    }

    private String armarNombreCompleto(IntegrantePersonal personal) {
        return (personal.obtenerNombre() + " " + personal.obtenerApellidoPaterno() + " " +
                personal.obtenerApellidoMaterno()).trim();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCerrar.getScene().getWindow();
        escenario.close();
    }
}
