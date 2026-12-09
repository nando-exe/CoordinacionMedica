package coordinacionmedica.controlador;

import coordinacionmedica.servicio.entidad.Constancia;
import coordinacionmedica.utilidad.Navegador;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * @author Mgg12
 */
public class ConstanciaDocumentoController {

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
        lblEstudiante.setText(constancia.obtenerNombreEstudiante());
        lblMatricula.setText("Matrícula: " + constancia.obtenerMatricula());
        lblCurso.setText(constancia.obtenerNombreCurso());
        lblHorario.setText("Horario: " + constancia.obtenerHorarioCurso());
        lblPeriodo.setText("Periodo: " + constancia.obtenerPeriodo());
        lblFolio.setText("Folio: " + constancia.obtenerFolio());
        lblFechaEmision.setText("Fecha de emisión: " + constancia.obtenerFechaEmision());
    }

    /* Sección: cierre del documento */
    @FXML
    private void cerrar(ActionEvent evento) {
        Navegador.cerrarVentana(pnlDocumento);
    }
}
