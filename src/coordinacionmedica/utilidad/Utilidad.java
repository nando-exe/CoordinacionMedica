package coordinacionmedica.utilidad;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * @author andre
 */
public final class Utilidad {

    private Utilidad() {
    }

    /* Sección: mensajes al usuario */
    public static void generarAlerta(String tituloAlerta, String contenidoAlerta,
            Alert.AlertType tipoAlerta) {
        Alert alerta = new Alert(tipoAlerta);
        alerta.setTitle(tituloAlerta);
        alerta.setHeaderText(null);
        alerta.setContentText(contenidoAlerta);
        alerta.showAndWait();
    }

    public static boolean mostrarConfirmacion(String tituloAlerta, String contenidoAlerta) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(tituloAlerta);
        alerta.setHeaderText(null);
        alerta.setContentText(contenidoAlerta);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }
}
