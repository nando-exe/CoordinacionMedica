package coordinacionmedica;

import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * @author andre
 */
public class CoordinacionMedica extends Application {

    /* Sección: arranque de la aplicación */
    @Override
    public void start(Stage escenarioPrincipal) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("AutenticacionView");
            escenarioPrincipal.setScene(new Scene(cargador.<Parent>getRoot()));
            escenarioPrincipal.setTitle("Inicio de sesion");
            escenarioPrincipal.show();
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo abrir el inicio de sesion",
                    Alert.AlertType.ERROR);
        }
    }

    public static void main(String[] argumentos) {
        launch(argumentos);
    }
}
