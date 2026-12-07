package coordinacionmedica.controlador;

import coordinacionmedica.servicio.entidad.Constancia;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.io.File;
import java.io.IOException;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.print.PrinterJob;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javax.imageio.ImageIO;

/**
 * @author Mgg12
 */
public class ConstanciaDocumentoController {

    private static final String FORMATO_IMAGEN = "png";
    private static final String MENSAJE_ERROR_DOCUMENTO =
            "No se pudo generar el documento de la constancia";

    private Constancia constancia;

    @FXML
    private VBox pnlDocumento;
    @FXML
    private Label lblEstudiante;
    @FXML
    private Label lblMatricula;
    @FXML
    private Label lblCurso;
    @FXML
    private Label lblHorario;
    @FXML
    private Label lblPeriodo;
    @FXML
    private Label lblFolio;
    @FXML
    private Label lblFechaEmision;

    /* Sección: llenado del documento */
    public void inicializarConstancia(Constancia constancia) {
        this.constancia = constancia;
        lblEstudiante.setText(constancia.obtenerNombreEstudiante());
        lblMatricula.setText("Matrícula: " + constancia.obtenerMatricula());
        lblCurso.setText(constancia.obtenerNombreCurso());
        lblHorario.setText("Horario: " + constancia.obtenerHorarioCurso());
        lblPeriodo.setText("Periodo: " + constancia.obtenerPeriodo());
        lblFolio.setText("Folio: " + constancia.obtenerFolio());
        lblFechaEmision.setText("Fecha de emisión: " + constancia.obtenerFechaEmision());
    }

    /* Sección: descarga e impresión del documento */
    @FXML
    private void descargarConstancia(ActionEvent evento) {
        FileChooser selector = new FileChooser();
        selector.setTitle("Guardar constancia");
        selector.setInitialFileName(constancia.obtenerFolio() + "." + FORMATO_IMAGEN);
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Imagen PNG", "*." + FORMATO_IMAGEN));
        File archivo = selector.showSaveDialog(pnlDocumento.getScene().getWindow());
        if (archivo == null) {
            return;
        }
        try {
            WritableImage imagen = pnlDocumento.snapshot(null, null);
            ImageIO.write(SwingFXUtils.fromFXImage(imagen, null), FORMATO_IMAGEN, archivo);
            Utilidad.generarAlerta("Constancia descargada",
                    "La constancia se guardó en " + archivo.getAbsolutePath(),
                    Alert.AlertType.INFORMATION);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", MENSAJE_ERROR_DOCUMENTO, Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void imprimirConstancia(ActionEvent evento) {
        PrinterJob trabajo = PrinterJob.createPrinterJob();
        if (trabajo == null) {
            Utilidad.generarAlerta("Impresión", "No hay una impresora disponible.",
                    Alert.AlertType.WARNING);
            return;
        }
        if (trabajo.showPrintDialog(pnlDocumento.getScene().getWindow())) {
            if (trabajo.printPage(pnlDocumento)) {
                trabajo.endJob();
            } else {
                Utilidad.generarAlerta("Error", MENSAJE_ERROR_DOCUMENTO, Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void cerrar(ActionEvent evento) {
        Navegador.cerrarVentana(pnlDocumento);
    }
}
