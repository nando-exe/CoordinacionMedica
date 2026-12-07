package coordinacionmedica.utilidad;

import coordinacionmedica.CoordinacionMedica;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * @author yajseel
 */
public final class Navegador {

    private static final String CARPETA_VISTAS = "vista/";
    private static final String EXTENSION_VISTA = ".fxml";

    private Navegador() {
    }

    /* Sección: carga y apertura de vistas */
    // Regresa el cargador para que quien abre la vista le pase sus datos al controlador
    // antes de mostrarla
    public static FXMLLoader cargarVista(String nombreVista) throws IOException {
        FXMLLoader cargador = new FXMLLoader(CoordinacionMedica.class.getResource(
                CARPETA_VISTAS + nombreVista + EXTENSION_VISTA));
        cargador.load();
        return cargador;
    }

    // Espera a que se cierre para que quien la abrio pueda refrescar sus datos al regresar
    public static void mostrarVentana(FXMLLoader cargador, String titulo, Node nodoOrigen) {
        Stage escenario = new Stage();
        escenario.setScene(new Scene(cargador.<Parent>getRoot()));
        escenario.setTitle(titulo);
        escenario.setResizable(false);
        if (nodoOrigen != null && nodoOrigen.getScene() != null) {
            Window ventanaPadre = nodoOrigen.getScene().getWindow();
            escenario.initOwner(ventanaPadre);
            escenario.initModality(Modality.WINDOW_MODAL);
        } else {
            escenario.initModality(Modality.APPLICATION_MODAL);
        }
        escenario.showAndWait();
    }

    public static void cambiarPantalla(FXMLLoader cargador, String titulo, Node nodoOrigen) {
        Stage escenario = (Stage) nodoOrigen.getScene().getWindow();
        escenario.setScene(new Scene(cargador.<Parent>getRoot()));
        escenario.setTitle(titulo);
        escenario.centerOnScreen();
        escenario.show();
    }

    /* Sección: cierre de ventanas */
    public static void cerrarVentana(Node nodo) {
        Stage escenario = (Stage) nodo.getScene().getWindow();
        escenario.close();
    }
}
