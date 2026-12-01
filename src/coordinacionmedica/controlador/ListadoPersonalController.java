package coordinacionmedica.controlador;

import coordinacionmedica.modelo.correo.CorreoSimulado;
import coordinacionmedica.modelo.dao.GestionPersonalMemoriaDAO;
import coordinacionmedica.servicio.GestionPersonalService;
import coordinacionmedica.servicio.pojo.IntegrantePersonal;
import coordinacionmedica.utilidades.Utilidades;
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
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controlador de ListadoPersonalView: listado de personal activo (CU-20).
 *
 * @author Lily Reyes Javier Yajseel
 */
public class ListadoPersonalController implements Initializable {

    @FXML
    private TableView<IntegrantePersonal> tvPersonal;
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

    private GestionPersonalService personalService;
    private String nombreUsuarioEnSesion;
    private boolean hayPersonalParaMostrar;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        // Al existir la base de datos y el servidor de correo solo se cambian estas dos clases
        personalService = new GestionPersonalService(new GestionPersonalMemoriaDAO(), new CorreoSimulado());
        configurarColumnas();
        cargarPersonal();
    }

    /**
     * Guarda el usuario en sesion para impedir que la Coordinadora se de de baja a si misma.
     */
    public void inicializarSesion(String nombreUsuarioEnSesion) {
        this.nombreUsuarioEnSesion = nombreUsuarioEnSesion;
    }

    /**
     * Indica si el listado se pudo cargar y tiene personal activo. Quien abre la ventana debe
     * consultarlo antes de mostrarla (el aviso al usuario ya se dio al cargar).
     */
    public boolean verificarSiHayPersonalParaMostrar() {
        return hayPersonalParaMostrar;
    }

    @FXML
    private void editarPersonal(ActionEvent evento) {
        IntegrantePersonal seleccionado = tvPersonal.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Utilidades.generarAlerta("Selección requerida",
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
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/coordinacionmedica/vista/GestionarPersonalView.fxml"));
            Parent vista = cargador.load();
            GestionarPersonalController controlador = cargador.getController();
            controlador.inicializarEdicion(personal, nombreUsuarioEnSesion);
            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.setTitle("Editar personal");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
        } catch (IOException excepcion) {
            Utilidades.generarAlerta("Error", "No se pudo abrir la pantalla de edición.",
                    Alert.AlertType.ERROR);
        }
    }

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
            List<IntegrantePersonal> personalActivo = personalService.obtenerPersonalActivo();
            tvPersonal.setItems(FXCollections.observableArrayList(personalActivo));
            hayPersonalParaMostrar = !personalActivo.isEmpty();
            if (!hayPersonalParaMostrar) {
                Utilidades.generarAlerta("Gestión de personal", "No hay personal activo",
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            Utilidades.generarAlerta("Error",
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
        return (personal.obtenerNombre() + " " + personal.obtenerApellidoPaterno() + " "
                + personal.obtenerApellidoMaterno()).trim();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCerrar.getScene().getWindow();
        escenario.close();
    }
}
