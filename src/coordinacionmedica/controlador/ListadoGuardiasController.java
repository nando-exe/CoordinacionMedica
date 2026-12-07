package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.GuardiaDAO;
import coordinacionmedica.servicio.GuardiaServicio;
import coordinacionmedica.servicio.entidad.Guardia;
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
public class ListadoGuardiasController implements Initializable {

    @FXML
    private TableView<Guardia> tblGuardias;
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

    private GuardiaServicio guardiaServicio;
    private boolean hayGuardiasParaMostrar;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        guardiaServicio = new GuardiaServicio(new GuardiaDAO());
        configurarColumnas();
        cargarGuardias();
    }

    // Se consulta antes de mostrar la ventana para no abrir un catalogo vacio;
    // FA08 y EX01 ya avisaron al usuario
    public boolean verificarSiHayGuardiasParaMostrar() {
        return hayGuardiasParaMostrar;
    }

    /* Sección: acciones de los botones */
    @FXML
    private void editarGuardia(ActionEvent evento) {
        Guardia guardiaSeleccionada = tblGuardias.getSelectionModel().getSelectedItem();
        if (guardiaSeleccionada == null) {
            Utilidad.generarAlerta("Selección requerida",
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
            FXMLLoader cargador = Navegador.cargarVista("GestionarGuardiaView");
            GestionarGuardiaController controlador = cargador.getController();
            controlador.inicializarEdicion(guardia);
            Navegador.mostrarVentana(cargador, "Editar guardia", tblGuardias);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo abrir la pantalla de edición.",
                    Alert.AlertType.ERROR);
        }
    }

    /* Sección: carga del catálogo de guardias */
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
            List<Guardia> guardiasActivas = guardiaServicio.obtenerGuardiasActivas();
            tblGuardias.setItems(FXCollections.observableArrayList(guardiasActivas));
            hayGuardiasParaMostrar = !guardiasActivas.isEmpty();
            if (!hayGuardiasParaMostrar) {
                Utilidad.generarAlerta("Gestión de guardias", "No hay guardias activas",
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error",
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
