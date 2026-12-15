package coordinacionmedica.utilidad;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

/**
 * @author yajseel
 */
public final class VentanaConfirmacion {

    private static final String TEXTO_BOTON_CANCELAR = "Cancelar";
    private static final String TEXTO_BOTON_DAR_DE_BAJA = "Dar de baja";
    private static final String ESTILO_BOTON_DE_BAJA =
            "-fx-background-color: #8e2424; -fx-text-fill: white;";

    private VentanaConfirmacion() {
    }

    public static boolean solicitarConfirmacion(String titulo, String texto,
            String textoBotonDeAccion) {
        return mostrarConfirmacion(titulo, texto, textoBotonDeAccion, "");
    }

    public static boolean solicitarConfirmacionDeBaja(String titulo, String texto) {
        return mostrarConfirmacion(titulo, texto, TEXTO_BOTON_DAR_DE_BAJA,
                ESTILO_BOTON_DE_BAJA);
    }

    private static boolean mostrarConfirmacion(String titulo, String texto,
            String textoBotonDeAccion, String estiloBotonDeAccion) {
        ButtonType botonCancelar = new ButtonType(TEXTO_BOTON_CANCELAR,
                ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType botonDeAccion = new ButtonType(textoBotonDeAccion,
                ButtonBar.ButtonData.OK_DONE);
        Alert confirmacion = new Alert(Alert.AlertType.NONE, "", botonCancelar, botonDeAccion);
        confirmacion.setTitle(titulo);
        confirmacion.setHeaderText(titulo);
        confirmacion.setContentText(texto);
        confirmacion.getDialogPane().lookupButton(botonDeAccion).setStyle(estiloBotonDeAccion);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        return respuesta.isPresent() && respuesta.get() == botonDeAccion;
    }
}
