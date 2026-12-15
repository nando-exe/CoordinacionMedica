package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.ConstanciaDAO;
import coordinacionmedica.servicio.ConstanciaServicio;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.entidad.Constancia;
import coordinacionmedica.servicio.entidad.enumeracion.EstadoValidacionConstancia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoValidacionConstancia;
import coordinacionmedica.utilidad.Utilidad;
import coordinacionmedica.utilidad.VentanaConfirmacion;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * @author yajseel
 */
public class DetalleConstanciaController implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(DetalleConstanciaController.class.getName());
    private static final String TITULO_ALERTAS = "Validación de constancia";
    private static final String TITULO_CONFIRMACION = "Confirmar validación";
    private static final String TITULO_ERROR = "Error";
    private static final String TEXTO_BOTON_CONFIRMAR = "Confirmar";
    private static final String MENSAJE_NO_PENDIENTE =
            "La constancia ya no está pendiente de validar.";
    private static final String MENSAJE_ERROR_DE_BASE_DE_DATOS =
            "Error de base de datos. La constancia no fue validada.";
    private static final String MENSAJE_ERROR_AL_CONFIRMAR =
            "No se pudo confirmar la validación. Los cambios fueron revertidos.";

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

    @FXML
    private void validarConstancia(ActionEvent evento) {
        boolean confirmoLaValidacion = VentanaConfirmacion.solicitarConfirmacion(
                TITULO_CONFIRMACION, "¿Desea validar la constancia " + constancia.obtenerFolio() +
                " de " + constancia.obtenerNombreEstudiante() +
                "? Su estado cambiará a VALIDADA.", TEXTO_BOTON_CONFIRMAR);
        if (!confirmoLaValidacion) {
            return;
        }
        ResultadoValidacionConstancia resultado;
        try {
            resultado = constanciaServicio.validarConstancia(constancia.obtenerIdConstancia());
        } catch (ConfirmacionTransaccionExcepcion excepcion) {
            informarErrorYCerrar(MENSAJE_ERROR_AL_CONFIRMAR, excepcion);
            return;
        } catch (SQLException excepcion) {
            informarErrorYCerrar(MENSAJE_ERROR_DE_BASE_DE_DATOS, excepcion);
            return;
        }
        procesarResultado(resultado);
    }

    @FXML
    private void regresarAlListado(ActionEvent evento) {
        cerrarVentana();
    }

    private void procesarResultado(ResultadoValidacionConstancia resultado) {
        switch (resultado) {
            case VALIDADA:
                mostrarEstado(EstadoValidacionConstancia.VALIDADA);
                break;
            case CONSTANCIA_NO_PENDIENTE:
                Utilidad.generarAlerta(TITULO_ALERTAS, MENSAJE_NO_PENDIENTE,
                        Alert.AlertType.WARNING);
                cerrarVentana();
                break;
            default:
                break;
        }
    }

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

    private void informarErrorYCerrar(String mensaje, SQLException excepcion) {
        REGISTRADOR.log(Level.SEVERE, mensaje, excepcion);
        Utilidad.generarAlerta(TITULO_ERROR, mensaje, Alert.AlertType.ERROR);
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnRegresar.getScene().getWindow();
        escenario.close();
    }
}
