package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.GuardiaMemoriaDAO;
import coordinacionmedica.servicio.GuardiaService;
import coordinacionmedica.servicio.pojo.Guardia;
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
 * Controlador de ListadoGuardiasView: catalogo de guardias activas (CU-17).
 *
 * @author Lily Reyes Javier Yajseel
 */
public class ListadoGuardiasController implements Initializable {

    @FXML
    private TableView<Guardia> tvGuardias;
    @FXML
    private TableColumn<Guardia, String> colNombre;
    @FXML
    private TableColumn<Guardia, String> colDescripcion;
    @FXML
    private TableColumn<Guardia, String> colHorario;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnCerrar;

    private GuardiaService guardiaService;
    private boolean hayGuardiasParaMostrar;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        // Al existir la base de datos solo se cambia GuardiaMemoriaDAO por GuardiaDAO
        guardiaService = new GuardiaService(new GuardiaMemoriaDAO());
        configurarColumnas();
        cargarGuardias();
    }

    /**
     * Indica si el catalogo se pudo cargar y tiene guardias activas. Quien abre la ventana
     * debe consultarlo antes de mostrarla (FA08 y EX01 ya informan al usuario).
     */
    public boolean verificarSiHayGuardiasParaMostrar() {
        return hayGuardiasParaMostrar;
    }

    @FXML
    private void editarGuardia(ActionEvent evento) {
        Guardia guardiaSeleccionada = tvGuardias.getSelectionModel().getSelectedItem();
        if (guardiaSeleccionada == null) {
            Utilidades.generarAlerta("Selección requerida",
                    "Selecciona una guardia para editarla.", Alert.AlertType.WARNING);
            return;
        }
        abrirFormularioDeEdicion(guardiaSeleccionada);
        recargarGuardias();
    }

    @FXML
    private void cerrarListado(ActionEvent evento) {
        cerrarVentana();
    }

    private void abrirFormularioDeEdicion(Guardia guardia) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/coordinacionmedica/vista/GestionarGuardiaView.fxml"));
            Parent vista = cargador.load();
            GestionarGuardiaController controlador = cargador.getController();
            controlador.inicializarEdicion(guardia);
            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.setTitle("Editar guardia");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
        } catch (IOException excepcion) {
            Utilidades.generarAlerta("Error", "No se pudo abrir la pantalla de edición.",
                    Alert.AlertType.ERROR);
        }
    }

    // Despues de editar o dar de baja, el catalogo se refresca y puede quedar vacio
    private void recargarGuardias() {
        cargarGuardias();
        if (!hayGuardiasParaMostrar) {
            cerrarVentana();
        }
    }

    private void cargarGuardias() {
        hayGuardiasParaMostrar = false;
        try {
            List<Guardia> guardiasActivas = guardiaService.obtenerGuardiasActivas();
            tvGuardias.setItems(FXCollections.observableArrayList(guardiasActivas));
            hayGuardiasParaMostrar = !guardiasActivas.isEmpty();
            if (!hayGuardiasParaMostrar) {
                Utilidades.generarAlerta("Gestión de guardias", "No hay guardias activas",
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            Utilidades.generarAlerta("Error",
                    "Error de base de datos. No se pudo consultar el catálogo de guardias.",
                    Alert.AlertType.ERROR);
        }
    }

    private void configurarColumnas() {
        colNombre.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerNombre()));
        colDescripcion.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerDescripcion()));
        colHorario.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerHorario()));
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCerrar.getScene().getWindow();
        escenario.close();
    }
}
