package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.AreaDAO;
import coordinacionmedica.servicio.AreaServicio;
import coordinacionmedica.servicio.entidad.Area;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroArea;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;

/**
 * @author Mgg12
 */
public class RegistrarAreaController implements Initializable {

    private static final String ESTILO_CAMPO_CON_ERROR = "-fx-border-color: #c62828;";

    private AreaServicio areaServicio;

    @FXML
    private TextField txtNombre;
    @FXML
    private Label lblErrorNombre;
    @FXML
    private TextArea txtDescripcion;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        areaServicio = new AreaServicio(new AreaDAO());
        limitarLongitud(txtNombre, Area.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtDescripcion, Area.LONGITUD_MAXIMA_DESCRIPCION);
    }

    /* Sección: registro del área */
    @FXML
    private void guardarArea(ActionEvent evento) {
        limpiarError();
        Area area = new Area();
        area.establecerNombre(txtNombre.getText());
        area.establecerDescripcion(txtDescripcion.getText());
        try {
            ResultadoRegistroArea resultado = areaServicio.registrarArea(area);
            procesarResultado(resultado);
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo registrar el área",
                    Alert.AlertType.ERROR);
            Navegador.cerrarVentana(txtNombre);
        }
    }

    private void procesarResultado(ResultadoRegistroArea resultado) {
        switch (resultado) {
            case NOMBRE_VACIO:
                marcarError("El nombre del área es obligatorio");
                break;
            case NOMBRE_DUPLICADO:
                marcarError("Ya existe un área con ese nombre");
                Utilidad.generarAlerta("Área duplicada", "Ya existe un área con ese nombre",
                        Alert.AlertType.WARNING);
                break;
            default:
                Utilidad.generarAlerta("Registro exitoso", "Área registrada correctamente",
                        Alert.AlertType.INFORMATION);
                Navegador.cerrarVentana(txtNombre);
                break;
        }
    }

    @FXML
    private void cancelarRegistro(ActionEvent evento) {
        Navegador.cerrarVentana(txtNombre);
    }

    /* Sección: manejo de errores del formulario */
    private void marcarError(String mensaje) {
        txtNombre.setStyle(ESTILO_CAMPO_CON_ERROR);
        lblErrorNombre.setText(mensaje);
        txtNombre.requestFocus();
    }

    private void limpiarError() {
        txtNombre.setStyle("");
        lblErrorNombre.setText("");
    }

    private void limitarLongitud(TextInputControl campo, int longitudMaxima) {
        campo.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().length() <= longitudMaxima ? cambio : null));
    }
}
