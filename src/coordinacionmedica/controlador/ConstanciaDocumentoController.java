package coordinacionmedica.controlador;

import coordinacionmedica.servicio.entidad.Constancia;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.io.File;
import java.io.IOException;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javax.imageio.ImageIO;

/**
 * @author Mgg12
 */
public class ConstanciaDocumentoController {

    @FXML
    private Label lblAvisoValidacion;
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
    @FXML
    private Button btnDescargar;

    private String folioActual;

    /* Sección: llenado del documento */
    public void inicializarConstancia(Constancia constancia) {
        folioActual = constancia.obtenerFolio();
        lblEstudiante.setText(constancia.obtenerNombreEstudiante());
        lblMatricula.setText("Matrícula: " + constancia.obtenerMatricula());
        lblCurso.setText(constancia.obtenerNombreCurso());
        lblHorario.setText("Horario: " + constancia.obtenerHorarioCurso());
        lblPeriodo.setText("Periodo: " + constancia.obtenerPeriodo());
        String folio = constancia.obtenerFolio();
        String fechaEmision = constancia.obtenerFechaEmision();
        lblFolio.setText("Folio: " + (folio != null ? folio : "Por asignar"));
        lblFechaEmision.setText("Fecha de emisión: " +
                (fechaEmision != null ? fechaEmision : "Pendiente"));

        boolean estaValidada = constancia.verificarSiEstaValidada();
        lblAvisoValidacion.setVisible(!estaValidada);
        lblAvisoValidacion.setManaged(!estaValidada);
        if (!estaValidada) {
            lblAvisoValidacion.setText(constancia.verificarSiFueGenerada()
                    ? "VISTA PREVIA — Pendiente de validar. Debes validarla en \"Validar constancias\" para descargarla o imprimirla."
                    : "VISTA PREVIA — Constancia aún no generada. Presiona Generar y luego valídala en \"Validar constancias\" para descargarla o imprimirla.");
        }
        btnDescargar.setDisable(!estaValidada);
    }

    /* Sección: descarga, impresión y cierre del documento */
    @FXML
    private void descargar(ActionEvent evento) {
        FileChooser selectorArchivo = new FileChooser();
        selectorArchivo.setTitle("Guardar constancia");
        File carpetaDescargas = new File(System.getProperty("user.home"), "Downloads");
        if (carpetaDescargas.isDirectory()) {
            selectorArchivo.setInitialDirectory(carpetaDescargas);
        }
        String nombreBase = (folioActual != null && !folioActual.isEmpty())
                ? "Constancia_" + folioActual
                : "Constancia";
        selectorArchivo.setInitialFileName(nombreBase + ".png");
        selectorArchivo.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagen PNG (*.png)", "*.png"));

        File archivo = selectorArchivo.showSaveDialog(pnlDocumento.getScene().getWindow());
        if (archivo == null) {
            return;
        }
        try {
            WritableImage imagen = pnlDocumento.snapshot(new SnapshotParameters(), null);
            ImageIO.write(SwingFXUtils.fromFXImage(imagen, null), "png", archivo);
            Utilidad.generarAlerta("Constancia descargada",
                    "Se guardó la constancia en:\n" + archivo.getAbsolutePath(),
                    Alert.AlertType.INFORMATION);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error al guardar",
                    "No se pudo guardar el archivo de la constancia.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cerrar(ActionEvent evento) {
        Navegador.cerrarVentana(pnlDocumento);
    }
}
