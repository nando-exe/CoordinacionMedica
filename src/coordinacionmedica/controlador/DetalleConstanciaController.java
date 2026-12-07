package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.ConstanciaDAO;
import coordinacionmedica.servicio.ConstanciaServicio;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.entidad.Constancia;
import coordinacionmedica.servicio.entidad.enumeracion.EstadoValidacionConstancia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoValidacionConstancia;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * @author yajseel
 */
public class DetalleConstanciaController implements Initializable {

    private static final String TITULO_ALERTAS = "Validación de constancia";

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
    private Button btnVerDocumento;
    @FXML
    private Button btnCerrar;

    private ConstanciaServicio constanciaServicio;
    private Constancia constancia;

    /* Sección: inicialización y datos de la constancia */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        constanciaServicio = new ConstanciaServicio(new ConstanciaDAO());
    }

    public void inicializarConstancia(Constancia constancia) {
        this.constancia = constancia;
        lblFolio.setText("Folio: " + constancia.obtenerFolio());
        lblEstudiante.setText("Estudiante: " + constancia.obtenerNombreEstudiante());
        lblCurso.setText("Curso: " + constancia.obtenerNombreCurso());
        lblPeriodo.setText("Periodo: " + constancia.obtenerPeriodo());
        lblFechaEmision.setText("Fecha de emisión: " + constancia.obtenerFechaEmision());
        mostrarEstado(constancia.obtenerEstado());
    }

    /* Sección: acciones de los botones */
    @FXML
    private void validarConstancia(ActionEvent evento) {
        if (!confirmarValidacion()) {
            return;
        }
        try {
            ResultadoValidacionConstancia resultado =
                    constanciaServicio.validarConstancia(constancia.obtenerIdConstancia());
            procesarResultado(resultado);
        } catch (ConfirmacionTransaccionExcepcion excepcion) {
            Utilidad.generarAlerta("Error",
                    "No se pudo confirmar la validación. Los cambios fueron revertidos.",
                    Alert.AlertType.ERROR);
            cerrarVentana();
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error",
                    "Error de base de datos. La constancia no fue validada.",
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    @FXML
    private void abrirDocumento(ActionEvent evento) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("ConstanciaDocumentoView");
            ConstanciaDocumentoController controlador = cargador.getController();
            controlador.inicializarConstancia(constancia);
            Navegador.mostrarVentana(cargador, "Constancia " + constancia.obtenerFolio(),
                    btnCerrar);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo generar el documento de la constancia",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cerrarDetalles(ActionEvent evento) {
        cerrarVentana();
    }

    /* Sección: resultado de la validación y estado de la constancia */
    private void procesarResultado(ResultadoValidacionConstancia resultado) {
        switch (resultado) {
            case VALIDADA:
                mostrarEstado(EstadoValidacionConstancia.VALIDADA);
                Utilidad.generarAlerta(TITULO_ALERTAS, "Constancia validada con éxito",
                        Alert.AlertType.INFORMATION);
                break;
            case CONSTANCIA_NO_PENDIENTE:
                Utilidad.generarAlerta(TITULO_ALERTAS,
                        "La constancia ya no está pendiente de validar.",
                        Alert.AlertType.WARNING);
                cerrarVentana();
                break;
            default:
                break;
        }
    }

    // Validada la constancia, se habilita el documento y ya no se puede validar de nuevo
    private void mostrarEstado(EstadoValidacionConstancia estado) {
        lblEstado.setText("Estado: " + estado);
        boolean estaValidada = estado == EstadoValidacionConstancia.VALIDADA;
        btnValidar.setDisable(estaValidada);
        btnVerDocumento.setDisable(!estaValidada);
    }

    private boolean confirmarValidacion() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle(TITULO_ALERTAS);
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Confirmas la validación de la constancia " +
                constancia.obtenerFolio() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCerrar.getScene().getWindow();
        escenario.close();
    }
}
