package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.GuardiaDAO;
import coordinacionmedica.servicio.GuardiaServicio;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoBajaGuardia;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * @author yajseel
 */
public class ListadoGuardiasController implements Initializable {

    private static final String ESTILO_TARJETA = "-fx-background-color: white; " +
            "-fx-border-color: #9e9e9e; -fx-border-radius: 3; -fx-background-radius: 3;";
    private static final String ESTILO_BOTON_PRINCIPAL =
            "-fx-background-color: #424242; -fx-text-fill: white;";
    private static final String ESTILO_BOTON_BAJA =
            "-fx-background-color: #8e2424; -fx-text-fill: white;";

    @FXML
    private TilePane pnlGuardias;

    private GuardiaServicio guardiaServicio;
    private boolean hayGuardiasParaMostrar;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        guardiaServicio = new GuardiaServicio(new GuardiaDAO());
        cargarGuardias();
    }

    // Se consulta antes de mostrar la ventana para no abrir un catalogo vacio;
    // PRE02 y EX01 ya avisaron al usuario
    public boolean verificarSiHayGuardiasParaMostrar() {
        return hayGuardiasParaMostrar;
    }

    /* Sección: acciones de cada tarjeta del catálogo */
    private void editarGuardia(Guardia guardia) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("GestionarGuardiaView");
            GestionarGuardiaController controlador = cargador.getController();
            controlador.inicializarEdicion(guardia);
            Navegador.mostrarVentana(cargador, "Modificar guardia", pnlGuardias);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo abrir la pantalla de edición.",
                    Alert.AlertType.ERROR);
        }
        recargarGuardias();
    }

    private void darDeBajaGuardia(Guardia guardia) {
        if (!confirmarBaja(guardia)) {
            return;
        }
        try {
            procesarResultadoDeBaja(guardiaServicio.darDeBajaGuardia(guardia.obtenerIdGuardia()));
        } catch (ConfirmacionTransaccionExcepcion excepcion) {
            Utilidad.generarAlerta("Error",
                    "No se pudo confirmar la operación. Los cambios fueron revertidos.",
                    Alert.AlertType.ERROR);
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error",
                    "Error de base de datos. La operación no fue realizada.",
                    Alert.AlertType.ERROR);
        }
        recargarGuardias();
    }

    private boolean confirmarBaja(Guardia guardia) {
        ButtonType botonCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType botonDarDeBaja = new ButtonType("Dar de baja", ButtonBar.ButtonData.OK_DONE);
        Alert confirmacion = new Alert(Alert.AlertType.NONE, "", botonCancelar, botonDarDeBaja);
        confirmacion.setTitle("Dar de baja guardia");
        confirmacion.setHeaderText("Dar de baja guardia");
        confirmacion.setContentText("¿Desea dar de baja la guardia " + guardia.obtenerNombre() +
                "? Su estado cambiará a INACTIVO y se conservará el historial.");
        confirmacion.getDialogPane().lookupButton(botonDarDeBaja).setStyle(ESTILO_BOTON_BAJA);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        return respuesta.isPresent() && respuesta.get() == botonDarDeBaja;
    }

    private void procesarResultadoDeBaja(ResultadoBajaGuardia resultado) {
        switch (resultado) {
            case DADA_DE_BAJA:
                Utilidad.generarAlerta("Baja de guardia",
                        "Guardia dada de baja con éxito", Alert.AlertType.INFORMATION);
                break;
            case GUARDIA_NO_DISPONIBLE:
                Utilidad.generarAlerta("Guardia no disponible",
                        "La guardia ya no está activa.", Alert.AlertType.WARNING);
                break;
            default:
                break;
        }
    }

    /* Sección: carga del catálogo de guardias */
    // Despues de editar o dar de baja, el catalogo se refresca y puede quedar vacio
    private void recargarGuardias() {
        cargarGuardias();
        if (!hayGuardiasParaMostrar) {
            cerrarVentana();
        }
    }

    private void cargarGuardias() {
        hayGuardiasParaMostrar = false;
        pnlGuardias.getChildren().clear();
        try {
            List<Guardia> guardiasActivas = guardiaServicio.obtenerGuardiasActivas();
            for (Guardia guardia : guardiasActivas) {
                pnlGuardias.getChildren().add(crearTarjeta(guardia));
            }
            hayGuardiasParaMostrar = !guardiasActivas.isEmpty();
            if (!hayGuardiasParaMostrar) {
                Utilidad.generarAlerta("Gestión de guardias", "No hay guardias activas",
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error",
                    "Error de base de datos. No se pudo consultar el catálogo de guardias.",
                    Alert.AlertType.ERROR);
        }
    }

    private VBox crearTarjeta(Guardia guardia) {
        Label lblNombre = new Label(guardia.obtenerNombre());
        lblNombre.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        Label lblHorario = new Label("Horario: " + guardia.obtenerHorario());
        lblHorario.setStyle("-fx-text-fill: #616161; -fx-font-size: 11px;");
        lblHorario.setWrapText(true);
        Button btnDarDeBaja = new Button("Dar de baja");
        btnDarDeBaja.setOnAction(evento -> darDeBajaGuardia(guardia));
        Button btnEditar = new Button("Editar");
        btnEditar.setStyle(ESTILO_BOTON_PRINCIPAL);
        btnEditar.setOnAction(evento -> editarGuardia(guardia));
        HBox pnlBotones = new HBox(8.0, btnDarDeBaja, btnEditar);
        pnlBotones.setAlignment(Pos.CENTER_RIGHT);
        VBox tarjeta = new VBox(6.0, lblNombre, lblHorario, pnlBotones);
        tarjeta.setStyle(ESTILO_TARJETA + " -fx-padding: 12;");
        return tarjeta;
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) pnlGuardias.getScene().getWindow();
        escenario.close();
    }
}
