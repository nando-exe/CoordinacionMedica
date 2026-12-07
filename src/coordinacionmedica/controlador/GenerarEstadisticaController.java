package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.EstadisticaDAO;
import coordinacionmedica.servicio.EstadisticaServicio;
import coordinacionmedica.servicio.entidad.EstadisticaResumen;
import coordinacionmedica.utilidad.Utilidad;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * @author Mgg12
 */
public class GenerarEstadisticaController implements Initializable {

    @FXML
    private ComboBox<String> cmbTipoEstadistica;
    @FXML
    private TextField txtPeriodo;
    @FXML
    private ComboBox<String> cmbAnioResidencia;
    @FXML
    private Button btnConsultar;
    @FXML
    private Button btnExportar;
    @FXML
    private TableView<EstadisticaResumen> tblEstadisticas;
    @FXML
    private TableColumn<EstadisticaResumen, String> colCategoria;
    @FXML
    private TableColumn<EstadisticaResumen, Integer> colTotal;
    @FXML
    private TableColumn<EstadisticaResumen, String> colDetalle;
    @FXML
    private BarChart<String, Number> graficaEstadisticas;
    @FXML
    private Label lblResumen;
    @FXML
    private Button btnCerrar;

    private EstadisticaServicio estadisticaServicio;
    private ObservableList<EstadisticaResumen> listaResultados;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        estadisticaServicio = new EstadisticaServicio(new EstadisticaDAO());
        listaResultados = FXCollections.observableArrayList();

        configurarControles();
        configurarTabla();
    }

    /* Sección: configuración de filtros y tabla */
    private void configurarControles() {
        cmbTipoEstadistica.setItems(FXCollections.observableArrayList(
                "Cursos", "Areas", "Horarios", "Asistencias"));
        cmbTipoEstadistica.getSelectionModel().selectFirst();
        cmbTipoEstadistica.valueProperty().addListener(
                (observable, anterior, nuevo) -> actualizarEstadoPeriodo(nuevo));

        cmbAnioResidencia.setItems(FXCollections.observableArrayList(
                "Todos", "1", "2", "3", "4"));
        cmbAnioResidencia.getSelectionModel().selectFirst();

        btnExportar.setDisable(true);
        actualizarEstadoPeriodo(cmbTipoEstadistica.getValue());
    }

    private void actualizarEstadoPeriodo(String tipoSeleccionado) {
        boolean aplicaPeriodo = "Cursos".equals(tipoSeleccionado);
        txtPeriodo.setDisable(!aplicaPeriodo);
        if (!aplicaPeriodo) {
            txtPeriodo.clear();
            txtPeriodo.setPromptText("Solo aplica a Cursos");
        } else {
            txtPeriodo.setPromptText("Ej. 2026-A");
        }
    }

    private void configurarTabla() {
        colCategoria.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerCategoria()));
        colTotal.setCellValueFactory(celda -> new SimpleObjectProperty<>(
                celda.getValue().obtenerTotal()));
        colDetalle.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerDetalle()));
        tblEstadisticas.setPlaceholder(new Label("No hay estadisticas para mostrar."));
        tblEstadisticas.setItems(listaResultados);
    }

    /* Sección: consulta y gráfica de estadísticas */
    @FXML
    private void consultarEstadisticas(ActionEvent evento) {
        String tipo = cmbTipoEstadistica.getValue();
        String periodo = txtPeriodo.getText();
        int anio = obtenerAnioSeleccionado();

        try {
            List<EstadisticaResumen> resultados = estadisticaServicio.obtenerEstadisticas(
                    tipo, periodo, anio);

            listaResultados.setAll(resultados);
            actualizarGrafica(tipo, resultados);
            btnExportar.setDisable(resultados.isEmpty());

            /* FA01 - Sin datos para los filtros */
            if (resultados.isEmpty()) {
                lblResumen.setText("Sin informacion para los filtros seleccionados.");
                Utilidad.generarAlerta("Sin resultados",
                        "No hay informacion para los filtros seleccionados.",
                        Alert.AlertType.INFORMATION);
            } else {
                lblResumen.setText("Registros encontrados: " + resultados.size());
            }
        } catch (SQLException excepcion) {
            btnExportar.setDisable(true);
            Utilidad.generarAlerta("Error", "Error en la conexion de la base de datos.",
                    Alert.AlertType.ERROR);
        }
    }

    private int obtenerAnioSeleccionado() {
        String seleccion = cmbAnioResidencia.getValue();
        if (seleccion == null || "Todos".equals(seleccion)) {
            return 0;
        }
        return Integer.parseInt(seleccion);
    }

    /* Las categorias del eje se asignan antes que los datos; si no, JavaFX encima las
       etiquetas cuando la grafica se vuelve a llenar */
    private void actualizarGrafica(String tipo, List<EstadisticaResumen> resultados) {
        graficaEstadisticas.getData().clear();
        List<String> categorias = new ArrayList<>();
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName(tipo);
        for (EstadisticaResumen dato : resultados) {
            categorias.add(dato.obtenerCategoria());
            serie.getData().add(new XYChart.Data<>(dato.obtenerCategoria(),
                    dato.obtenerTotal()));
        }
        CategoryAxis ejeCategorias = (CategoryAxis) graficaEstadisticas.getXAxis();
        ejeCategorias.setCategories(FXCollections.observableArrayList(categorias));
        graficaEstadisticas.getData().add(serie);
    }

    /* Sección: exportación de resultados a CSV */
    @FXML
    private void exportarEstadisticas(ActionEvent evento) {
        if (listaResultados.isEmpty()) {
            Utilidad.generarAlerta("Aviso",
                    "Primero consulte estadisticas antes de exportar.",
                    Alert.AlertType.WARNING);
            return;
        }

        FileChooser selector = new FileChooser();
        selector.setTitle("Guardar estadisticas");
        selector.setInitialFileName("estadisticas_" +
                cmbTipoEstadistica.getValue().toLowerCase() + ".csv");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivo CSV (Excel)", "*.csv"));

        Stage escenario = (Stage) btnExportar.getScene().getWindow();
        File archivo = selector.showSaveDialog(escenario);
        if (archivo == null) {
            return;
        }

        try (PrintWriter escritor = new PrintWriter(new FileWriter(archivo))) {
            escritor.println("Categoria,Total,Detalle");
            for (EstadisticaResumen fila : listaResultados) {
                escritor.println("\"" + fila.obtenerCategoria().replace("\"", "\"\"") + "\"," +
                        fila.obtenerTotal() + ",\"" +
                        fila.obtenerDetalle().replace("\"", "\"\"") + "\"");
            }
            Utilidad.generarAlerta("Exito",
                    "Estadisticas exportadas correctamente en:\n" + archivo.getAbsolutePath(),
                    Alert.AlertType.INFORMATION);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo guardar el archivo exportado.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cerrarVentana(ActionEvent evento) {
        Stage escenario = (Stage) btnCerrar.getScene().getWindow();
        escenario.close();
    }
}
