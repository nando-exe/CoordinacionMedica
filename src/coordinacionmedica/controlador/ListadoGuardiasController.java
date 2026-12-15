package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.GuardiaDAO;
import coordinacionmedica.servicio.GuardiaServicio;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoBajaGuardia;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import coordinacionmedica.utilidad.VentanaConfirmacion;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * @author yajseel
 */
public class ListadoGuardiasController implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(ListadoGuardiasController.class.getName());
    private static final String ESTILO_TARJETA = "-fx-background-color: white; " +
            "-fx-border-color: #9e9e9e; -fx-border-radius: 3; -fx-background-radius: 3; " +
            "-fx-padding: 12;";
    private static final String ESTILO_BOTON_PRINCIPAL =
            "-fx-background-color: #424242; -fx-text-fill: white;";
    private static final String TITULO_ERROR = "Error";
    private static final String TITULO_GESTION = "Gestión de guardias";
    private static final String TITULO_BAJA = "Dar de baja guardia";
    private static final String MENSAJE_SIN_GUARDIAS = "No hay guardias activas";
    private static final String MENSAJE_GUARDIA_DADA_DE_BAJA = "Guardia dada de baja con éxito";
    private static final String MENSAJE_GUARDIA_NO_DISPONIBLE = "La guardia ya no está activa.";
    private static final String MENSAJE_ERROR_AL_ABRIR_EDICION =
            "No se pudo abrir la pantalla de edición.";
    private static final String MENSAJE_ERROR_AL_CONSULTAR =
            "Error de base de datos. No se pudo consultar el catálogo de guardias.";
    private static final String MENSAJE_ERROR_DE_BASE_DE_DATOS =
            "Error de base de datos. La operación no fue realizada.";
    private static final String MENSAJE_ERROR_AL_CONFIRMAR =
            "No se pudo confirmar la operación. Los cambios fueron revertidos.";

    @FXML
    private TilePane pnlGuardias;

    private GuardiaServicio guardiaServicio;
    private boolean hayGuardiasParaMostrar;

    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        guardiaServicio = new GuardiaServicio(new GuardiaDAO());
        cargarGuardias();
    }

    public boolean verificarSiHayGuardiasParaMostrar() {
        return hayGuardiasParaMostrar;
    }

    private void editarGuardia(Guardia guardia) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("GestionarGuardiaView");
            GestionarGuardiaController controlador = cargador.getController();
            controlador.inicializarEdicion(guardia);
            Navegador.mostrarVentana(cargador, "Modificar guardia", pnlGuardias);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, MENSAJE_ERROR_AL_ABRIR_EDICION, excepcion);
            Utilidad.generarAlerta(TITULO_ERROR, MENSAJE_ERROR_AL_ABRIR_EDICION,
                    Alert.AlertType.ERROR);
        }
        recargarGuardias();
    }

    private void darDeBajaGuardia(Guardia guardia) {
        boolean confirmoLaBaja = VentanaConfirmacion.solicitarConfirmacionDeBaja(TITULO_BAJA,
                "¿Desea dar de baja la guardia " + guardia.obtenerNombre() +
                "? Su estado cambiará a INACTIVO y se conservará el historial.");
        if (!confirmoLaBaja) {
            return;
        }
        ResultadoBajaGuardia resultado = null;
        try {
            resultado = guardiaServicio.darDeBajaGuardia(guardia.obtenerIdGuardia());
        } catch (ConfirmacionTransaccionExcepcion excepcion) {
            informarError(MENSAJE_ERROR_AL_CONFIRMAR, excepcion);
        } catch (SQLException excepcion) {
            informarError(MENSAJE_ERROR_DE_BASE_DE_DATOS, excepcion);
        }
        if (resultado != null) {
            procesarResultadoDeBaja(resultado);
        }
        recargarGuardias();
    }

    private void procesarResultadoDeBaja(ResultadoBajaGuardia resultado) {
        switch (resultado) {
            case DADA_DE_BAJA:
                Utilidad.generarAlerta(TITULO_BAJA, MENSAJE_GUARDIA_DADA_DE_BAJA,
                        Alert.AlertType.INFORMATION);
                break;
            case GUARDIA_NO_DISPONIBLE:
                Utilidad.generarAlerta(TITULO_BAJA, MENSAJE_GUARDIA_NO_DISPONIBLE,
                        Alert.AlertType.WARNING);
                break;
            default:
                break;
        }
    }

    private void recargarGuardias() {
        cargarGuardias();
        if (!hayGuardiasParaMostrar) {
            cerrarVentana();
        }
    }

    private void cargarGuardias() {
        hayGuardiasParaMostrar = false;
        pnlGuardias.getChildren().clear();
        List<Guardia> guardiasActivas;
        try {
            guardiasActivas = guardiaServicio.obtenerGuardiasActivas();
        } catch (SQLException excepcion) {
            informarError(MENSAJE_ERROR_AL_CONSULTAR, excepcion);
            return;
        }
        for (Guardia guardia : guardiasActivas) {
            pnlGuardias.getChildren().add(crearTarjeta(guardia));
        }
        hayGuardiasParaMostrar = !guardiasActivas.isEmpty();
        if (!hayGuardiasParaMostrar) {
            Utilidad.generarAlerta(TITULO_GESTION, MENSAJE_SIN_GUARDIAS,
                    Alert.AlertType.INFORMATION);
        }
    }

    private VBox crearTarjeta(Guardia guardia) {
        Label lblNombre = new Label(guardia.obtenerNombre());
        lblNombre.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        Label lblHorario = new Label("Horario: " + guardia.obtenerHorario());
        lblHorario.setStyle("-fx-text-fill: #616161; -fx-font-size: 11px;");
        lblHorario.setWrapText(true);
        Label lblEstudiante = new Label("Estudiante: " + guardia.obtenerEstudiante());
        lblEstudiante.setStyle("-fx-text-fill: #616161; -fx-font-size: 11px;");
        lblEstudiante.setWrapText(true);
        Button btnDarDeBaja = new Button("Dar de baja");
        btnDarDeBaja.setOnAction(evento -> darDeBajaGuardia(guardia));
        Button btnEditar = new Button("Editar");
        btnEditar.setStyle(ESTILO_BOTON_PRINCIPAL);
        btnEditar.setOnAction(evento -> editarGuardia(guardia));
        HBox pnlBotones = new HBox(8.0, btnDarDeBaja, btnEditar);
        pnlBotones.setAlignment(Pos.CENTER_RIGHT);
        VBox pnlTarjeta = new VBox(6.0, lblNombre, lblHorario, lblEstudiante, pnlBotones);
        pnlTarjeta.setStyle(ESTILO_TARJETA);
        return pnlTarjeta;
    }

    private void informarError(String mensaje, SQLException excepcion) {
        REGISTRADOR.log(Level.SEVERE, mensaje, excepcion);
        Utilidad.generarAlerta(TITULO_ERROR, mensaje, Alert.AlertType.ERROR);
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) pnlGuardias.getScene().getWindow();
        escenario.close();
    }
}
