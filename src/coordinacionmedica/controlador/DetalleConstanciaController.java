package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.ConstanciaDAO;
import coordinacionmedica.servicio.ConstanciaServicio;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.entidad.Constancia;
import coordinacionmedica.servicio.entidad.enumeracion.EstadoValidacionConstancia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoValidacionConstancia;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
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
    private Label lblMensajeValidada;
    @FXML
    private Button btnRegresar;
    @FXML
    private Button btnValidar;
    @FXML
    private Button btnImprimir;
    @FXML
    private Button btnDescargar;

    private ConstanciaServicio constanciaServicio;
    private Constancia constancia;

    /* Sección: inicialización y datos de la constancia */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        constanciaServicio = new ConstanciaServicio(new ConstanciaDAO());
    }

    public void inicializarConstancia(Constancia constancia) {
        this.constancia = constancia;
        lblFolio.setText(constancia.obtenerFolio());
        lblEstudiante.setText(constancia.obtenerNombreEstudiante());
        lblCurso.setText(constancia.obtenerNombreCurso());
        lblPeriodo.setText(constancia.obtenerPeriodo());
        lblFechaEmision.setText(constancia.obtenerFechaEmision());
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
    private void regresarAlListado(ActionEvent evento) {
        cerrarVentana();
    }

    /* Sección: resultado de la validación y estado de la constancia */
    private void procesarResultado(ResultadoValidacionConstancia resultado) {
        switch (resultado) {
            case VALIDADA:
                mostrarEstado(EstadoValidacionConstancia.VALIDADA);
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

    /* Una constancia validada muestra el mensaje de éxito y cambia Validar por Imprimir y
       Descargar, que quedan habilitados sin acción porque el sistema aún no genera archivos */
    private void mostrarEstado(EstadoValidacionConstancia estado) {
        lblEstado.setText(estado.toString().toUpperCase());
        boolean estaValidada = estado == EstadoValidacionConstancia.VALIDADA;
        mostrarElemento(lblMensajeValidada, estaValidada);
        mostrarElemento(btnImprimir, estaValidada);
        mostrarElemento(btnDescargar, estaValidada);
        mostrarElemento(btnValidar, !estaValidada);
    }

    private void mostrarElemento(Node elemento, boolean debeMostrarse) {
        elemento.setVisible(debeMostrarse);
        elemento.setManaged(debeMostrarse);
    }

    private boolean confirmarValidacion() {
        ButtonType botonCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType botonConfirmar = new ButtonType("Confirmar", ButtonBar.ButtonData.OK_DONE);
        Alert confirmacion = new Alert(Alert.AlertType.NONE, "", botonCancelar, botonConfirmar);
        confirmacion.setTitle("Confirmar validación");
        confirmacion.setHeaderText("Confirmar validación");
        confirmacion.setContentText("¿Desea validar la constancia " + constancia.obtenerFolio() +
                " de " + constancia.obtenerNombreEstudiante() +
                "? Su estado cambiará a VALIDADA.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        return respuesta.isPresent() && respuesta.get() == botonConfirmar;
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnRegresar.getScene().getWindow();
        escenario.close();
    }
}
