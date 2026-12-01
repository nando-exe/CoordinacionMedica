package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.ConstanciaRevisionMemoriaDAO;
import coordinacionmedica.servicio.ConstanciaRevisionService;
import coordinacionmedica.servicio.pojo.ConstanciaRevision;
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
 * Controlador de ListadoConstanciasView: constancias pendientes de validar (CU-18).
 *
 * @author Lily Reyes Javier Yajseel
 */
public class ListadoConstanciasController implements Initializable {

    @FXML
    private TableView<ConstanciaRevision> tvConstancias;
    @FXML
    private TableColumn<ConstanciaRevision, String> colFolio;
    @FXML
    private TableColumn<ConstanciaRevision, String> colEstudiante;
    @FXML
    private TableColumn<ConstanciaRevision, String> colCurso;
    @FXML
    private TableColumn<ConstanciaRevision, String> colFechaEmision;
    @FXML
    private Button btnRevisar;
    @FXML
    private Button btnCerrar;

    private ConstanciaRevisionService constanciaService;
    private boolean hayConstanciasParaMostrar;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        // Al existir la base de datos solo se cambia ConstanciaRevisionMemoriaDAO por ConstanciaDAO
        constanciaService = new ConstanciaRevisionService(new ConstanciaRevisionMemoriaDAO());
        configurarColumnas();
        cargarConstancias();
    }

    /**
     * Indica si el listado se pudo cargar y tiene constancias pendientes. Quien abre la
     * ventana debe consultarlo antes de mostrarla (FA03 y EX01 ya informan al usuario).
     */
    public boolean verificarSiHayConstanciasParaMostrar() {
        return hayConstanciasParaMostrar;
    }

    @FXML
    private void revisarConstancia(ActionEvent evento) {
        ConstanciaRevision seleccionada = tvConstancias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Utilidades.generarAlerta("Selección requerida",
                    "Selecciona una constancia para revisarla.", Alert.AlertType.WARNING);
            return;
        }
        abrirDetalles(seleccionada);
        recargarConstancias();
    }

    @FXML
    private void cerrarListado(ActionEvent evento) {
        cerrarVentana();
    }

    private void abrirDetalles(ConstanciaRevision constancia) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/coordinacionmedica/vista/DetallesConstanciaView.fxml"));
            Parent vista = cargador.load();
            DetallesConstanciaController controlador = cargador.getController();
            controlador.inicializarConstancia(constancia);
            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.setTitle("Detalles de la constancia");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
        } catch (IOException excepcion) {
            Utilidades.generarAlerta("Error", "No se pudo abrir la pantalla de detalles.",
                    Alert.AlertType.ERROR);
        }
    }

    // Despues de validar, el listado se refresca y puede quedar vacio
    private void recargarConstancias() {
        cargarConstancias();
        if (!hayConstanciasParaMostrar) {
            cerrarVentana();
        }
    }

    private void cargarConstancias() {
        hayConstanciasParaMostrar = false;
        try {
            List<ConstanciaRevision> pendientes = constanciaService.obtenerConstanciasPendientes();
            tvConstancias.setItems(FXCollections.observableArrayList(pendientes));
            hayConstanciasParaMostrar = !pendientes.isEmpty();
            if (!hayConstanciasParaMostrar) {
                Utilidades.generarAlerta("Validar constancias",
                        "No hay constancias pendientes de validar",
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            Utilidades.generarAlerta("Error",
                    "Error de base de datos. No se pudo consultar las constancias.",
                    Alert.AlertType.ERROR);
        }
    }

    private void configurarColumnas() {
        colFolio.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerFolio()));
        colEstudiante.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerNombreEstudiante()));
        colCurso.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerNombreCurso()));
        colFechaEmision.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerFechaEmision()));
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCerrar.getScene().getWindow();
        escenario.close();
    }
}
