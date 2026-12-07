package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.ConstanciaDAO;
import coordinacionmedica.servicio.ConstanciaServicio;
import coordinacionmedica.servicio.entidad.Constancia;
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
public class ListadoConstanciasController implements Initializable {

    @FXML
    private TableView<Constancia> tblConstancias;
    @FXML
    private TableColumn<Constancia, String> colFolio;
    @FXML
    private TableColumn<Constancia, String> colEstudiante;
    @FXML
    private TableColumn<Constancia, String> colCurso;
    @FXML
    private TableColumn<Constancia, String> colFechaEmision;
    @FXML
    private Button btnRevisar;
    @FXML
    private Button btnCerrar;

    private ConstanciaServicio constanciaServicio;
    private boolean hayConstanciasParaMostrar;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        constanciaServicio = new ConstanciaServicio(new ConstanciaDAO());
        configurarColumnas();
        cargarConstancias();
    }

    // Se consulta antes de mostrar la ventana para no abrir un listado vacio;
    // FA03 y EX01 ya avisaron al usuario
    public boolean verificarSiHayConstanciasParaMostrar() {
        return hayConstanciasParaMostrar;
    }

    /* Sección: acciones de los botones */
    @FXML
    private void revisarConstancia(ActionEvent evento) {
        Constancia seleccionada = tblConstancias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Utilidad.generarAlerta("Selección requerida",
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

    private void abrirDetalles(Constancia constancia) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("DetalleConstanciaView");
            DetalleConstanciaController controlador = cargador.getController();
            controlador.inicializarConstancia(constancia);
            Navegador.mostrarVentana(cargador, "Detalles de la constancia", tblConstancias);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo abrir la pantalla de detalles.",
                    Alert.AlertType.ERROR);
        }
    }

    /* Sección: carga de las constancias pendientes */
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
            List<Constancia> pendientes = constanciaServicio.obtenerConstanciasPendientes();
            tblConstancias.setItems(FXCollections.observableArrayList(pendientes));
            hayConstanciasParaMostrar = !pendientes.isEmpty();
            if (!hayConstanciasParaMostrar) {
                Utilidad.generarAlerta("Validar constancias",
                        "No hay constancias pendientes de validar",
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error",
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
