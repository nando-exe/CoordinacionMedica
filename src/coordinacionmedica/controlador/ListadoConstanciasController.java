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
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

/**
 * @author yajseel
 */
public class ListadoConstanciasController implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(ListadoConstanciasController.class.getName());
    private static final String ESTILO_BOTON_PRINCIPAL =
            "-fx-background-color: #424242; -fx-text-fill: white;";
    private static final String TITULO_ERROR = "Error";
    private static final String TITULO_LISTADO = "Validar constancias";
    private static final String MENSAJE_SIN_PENDIENTES = "No hay constancias pendientes de validar";
    private static final String MENSAJE_ERROR_AL_ABRIR_DETALLE =
            "No se pudo abrir la pantalla de detalles.";
    private static final String MENSAJE_ERROR_AL_CONSULTAR =
            "Error de base de datos. No se pudo consultar las constancias.";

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
    private TableColumn<Constancia, String> colEstado;
    @FXML
    private TableColumn<Constancia, Button> colAcciones;
    @FXML
    private Label lblTotal;

    private ConstanciaServicio constanciaServicio;
    private boolean hayConstanciasParaMostrar;

    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        constanciaServicio = new ConstanciaServicio(new ConstanciaDAO());
        configurarColumnas();
        cargarConstancias();
    }

    public boolean verificarSiHayConstanciasParaMostrar() {
        return hayConstanciasParaMostrar;
    }

    private void verDetalle(Constancia constancia) {
        abrirDetalles(constancia);
        recargarConstancias();
    }

    private void abrirDetalles(Constancia constancia) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("DetalleConstanciaView");
            DetalleConstanciaController controlador = cargador.getController();
            controlador.inicializarConstancia(constancia);
            Navegador.mostrarVentana(cargador, "Detalle de la constancia", tblConstancias);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, MENSAJE_ERROR_AL_ABRIR_DETALLE, excepcion);
            Utilidad.generarAlerta(TITULO_ERROR, MENSAJE_ERROR_AL_ABRIR_DETALLE,
                    Alert.AlertType.ERROR);
        }
    }

    private void recargarConstancias() {
        cargarConstancias();
        if (!hayConstanciasParaMostrar) {
            cerrarVentana();
        }
    }

    private void cargarConstancias() {
        hayConstanciasParaMostrar = false;
        List<Constancia> pendientes;
        try {
            pendientes = constanciaServicio.obtenerConstanciasPendientes();
        } catch (SQLException excepcion) {
            REGISTRADOR.log(Level.SEVERE, MENSAJE_ERROR_AL_CONSULTAR, excepcion);
            Utilidad.generarAlerta(TITULO_ERROR, MENSAJE_ERROR_AL_CONSULTAR,
                    Alert.AlertType.ERROR);
            return;
        }
        tblConstancias.setItems(FXCollections.observableArrayList(pendientes));
        hayConstanciasParaMostrar = !pendientes.isEmpty();
        lblTotal.setText(pendientes.size() + (pendientes.size() == 1 ?
                " constancia pendiente" : " constancias pendientes"));
        if (!hayConstanciasParaMostrar) {
            Utilidad.generarAlerta(TITULO_LISTADO, MENSAJE_SIN_PENDIENTES,
                    Alert.AlertType.INFORMATION);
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
        colEstado.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerEstado().toString().toUpperCase()));
        colAcciones.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(crearBotonVerDetalle(celda.getValue())));
    }

    private Button crearBotonVerDetalle(Constancia constancia) {
        Button btnVerDetalle = new Button("Ver detalle");
        btnVerDetalle.setStyle(ESTILO_BOTON_PRINCIPAL);
        btnVerDetalle.setOnAction(evento -> verDetalle(constancia));
        return btnVerDetalle;
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) tblConstancias.getScene().getWindow();
        escenario.close();
    }
}
