package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.ConstanciaRevisionMemoriaDAO;
import coordinacionmedica.servicio.ConstanciaRevisionService;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionException;
import coordinacionmedica.servicio.pojo.ConstanciaRevision;
import coordinacionmedica.servicio.pojo.enumeraciones.EstadoValidacionConstancia;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoValidacionConstancia;
import coordinacionmedica.utilidades.Utilidades;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.print.PrinterJob;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Controlador de DetallesConstanciaView: revision y validacion de una constancia (CU-18).
 *
 * @author Lily Reyes Javier Yajseel
 */
public class DetallesConstanciaController implements Initializable {

    private static final String TITULO_ALERTAS = "Validación de constancia";

    @FXML
    private VBox vbConstancia;
    @FXML
    private Label lblFolio;
    @FXML
    private Label lblEstudiante;
    @FXML
    private Label lblCurso;
    @FXML
    private Label lblPeriodo;
    @FXML
    private Label lblFechaEmision;
    @FXML
    private Label lblEstado;
    @FXML
    private Button btnValidar;
    @FXML
    private Button btnImprimir;
    @FXML
    private Button btnCerrar;

    private ConstanciaRevisionService constanciaService;
    private ConstanciaRevision constancia;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        // Al existir la base de datos solo se cambia ConstanciaRevisionMemoriaDAO por ConstanciaDAO
        constanciaService = new ConstanciaRevisionService(new ConstanciaRevisionMemoriaDAO());
    }

    /**
     * Muestra los datos de la constancia seleccionada en el listado.
     */
    public void inicializarConstancia(ConstanciaRevision constancia) {
        this.constancia = constancia;
        lblFolio.setText("Folio: " + constancia.obtenerFolio());
        lblEstudiante.setText("Estudiante: " + constancia.obtenerNombreEstudiante());
        lblCurso.setText("Curso: " + constancia.obtenerNombreCurso());
        lblPeriodo.setText("Periodo: " + constancia.obtenerPeriodo());
        lblFechaEmision.setText("Fecha de emisión: " + constancia.obtenerFechaEmision());
        mostrarEstado(constancia.obtenerEstado());
    }

    @FXML
    private void validarConstancia(ActionEvent evento) {
        if (!confirmarValidacion()) {
            return;
        }
        try {
            ResultadoValidacionConstancia resultado =
                    constanciaService.validarConstancia(constancia.obtenerIdConstancia());
            procesarResultado(resultado);
        } catch (ConfirmacionTransaccionException excepcion) {
            Utilidades.generarAlerta("Error",
                    "No se pudo confirmar la validación. Los cambios fueron revertidos.",
                    Alert.AlertType.ERROR);
            cerrarVentana();
        } catch (SQLException excepcion) {
            Utilidades.generarAlerta("Error",
                    "Error de base de datos. La constancia no fue validada.",
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    @FXML
    private void imprimirConstancia(ActionEvent evento) {
        PrinterJob trabajo = PrinterJob.createPrinterJob();
        if (trabajo == null) {
            Utilidades.generarAlerta("Impresión", "No hay una impresora disponible.",
                    Alert.AlertType.WARNING);
            return;
        }
        if (trabajo.showPrintDialog(btnCerrar.getScene().getWindow())) {
            if (trabajo.printPage(vbConstancia)) {
                trabajo.endJob();
            } else {
                Utilidades.generarAlerta("Impresión", "No se pudo imprimir la constancia.",
                        Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void cerrarDetalles(ActionEvent evento) {
        cerrarVentana();
    }

    private void procesarResultado(ResultadoValidacionConstancia resultado) {
        switch (resultado) {
            case VALIDADA:
                mostrarEstado(EstadoValidacionConstancia.VALIDADA);
                Utilidades.generarAlerta(TITULO_ALERTAS, "Constancia validada con éxito",
                        Alert.AlertType.INFORMATION);
                break;
            case CONSTANCIA_NO_PENDIENTE:
                Utilidades.generarAlerta(TITULO_ALERTAS,
                        "La constancia ya no está pendiente de validar.",
                        Alert.AlertType.WARNING);
                cerrarVentana();
                break;
            default:
                break;
        }
    }

    // Validada la constancia, se habilita la impresion y ya no se puede validar de nuevo
    private void mostrarEstado(EstadoValidacionConstancia estado) {
        lblEstado.setText("Estado: " + estado);
        boolean estaValidada = estado == EstadoValidacionConstancia.VALIDADA;
        btnValidar.setDisable(estaValidada);
        btnImprimir.setDisable(!estaValidada);
    }

    private boolean confirmarValidacion() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle(TITULO_ALERTAS);
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Confirmas la validación de la constancia "
                + constancia.obtenerFolio() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCerrar.getScene().getWindow();
        escenario.close();
    }
}
