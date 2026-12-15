package coordinacionmedica.controlador;

import coordinacionmedica.modelo.correo.CorreoSimulado;
import coordinacionmedica.modelo.dao.IntegrantePersonalDAO;
import coordinacionmedica.servicio.PersonalServicio;
import coordinacionmedica.servicio.entidad.IntegrantePersonal;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoBajaPersonal;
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
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * @author yajseel
 */
public class ListadoPersonalController implements Initializable {

    private static final Logger REGISTRADOR =
            Logger.getLogger(ListadoPersonalController.class.getName());
    private static final String ESTILO_BOTON_PRINCIPAL =
            "-fx-background-color: #424242; -fx-text-fill: white;";
    private static final String TITULO_ERROR = "Error";
    private static final String TITULO_GESTION = "Gestión de personal";
    private static final String TITULO_BAJA = "Dar de baja personal";
    private static final String MENSAJE_SIN_PERSONAL = "No hay personal activo";
    private static final String MENSAJE_BAJA_REALIZADA = "Baja realizada con éxito";
    private static final String MENSAJE_CUENTA_NO_ACTIVA = "La cuenta ya no está activa.";
    private static final String MENSAJE_CUENTA_PROPIA = "No puedes dar de baja tu propia cuenta.";
    private static final String MENSAJE_ASIGNACIONES_ACTIVAS =
            "Deben reasignarse las responsabilidades (estudiantes asignados) antes de la baja.";
    private static final String MENSAJE_ERROR_AL_ABRIR_EDICION =
            "No se pudo abrir la pantalla de edición.";
    private static final String MENSAJE_ERROR_AL_CONSULTAR =
            "Error de base de datos. No se pudo consultar el listado de personal.";
    private static final String MENSAJE_ERROR_DE_BASE_DE_DATOS =
            "Error de base de datos. La operación no fue realizada.";
    private static final String MENSAJE_ERROR_AL_CONFIRMAR =
            "No se pudo confirmar la operación. Los cambios fueron revertidos.";

    @FXML
    private TableView<IntegrantePersonal> tblPersonal;
    @FXML
    private TableColumn<IntegrantePersonal, String> colNombre;
    @FXML
    private TableColumn<IntegrantePersonal, String> colCorreo;
    @FXML
    private TableColumn<IntegrantePersonal, String> colRol;
    @FXML
    private TableColumn<IntegrantePersonal, HBox> colAcciones;

    private PersonalServicio personalServicio;
    private String nombreUsuarioEnSesion;
    private boolean hayPersonalParaMostrar;

    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        personalServicio = new PersonalServicio(new IntegrantePersonalDAO(), new CorreoSimulado());
        configurarColumnas();
        cargarPersonal();
    }

    public void inicializarSesion(String nombreUsuarioEnSesion) {
        this.nombreUsuarioEnSesion = nombreUsuarioEnSesion;
    }

    public boolean verificarSiHayPersonalParaMostrar() {
        return hayPersonalParaMostrar;
    }

    private void editarPersonal(IntegrantePersonal personal) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("GestionarPersonalView");
            GestionarPersonalController controlador = cargador.getController();
            controlador.inicializarEdicion(personal);
            Navegador.mostrarVentana(cargador, "Modificar personal", tblPersonal);
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE, MENSAJE_ERROR_AL_ABRIR_EDICION, excepcion);
            Utilidad.generarAlerta(TITULO_ERROR, MENSAJE_ERROR_AL_ABRIR_EDICION,
                    Alert.AlertType.ERROR);
        }
        recargarPersonal();
    }

    private void darDeBajaPersonal(IntegrantePersonal personal) {
        boolean confirmoLaBaja = VentanaConfirmacion.solicitarConfirmacionDeBaja(TITULO_BAJA,
                "¿Desea dar de baja a " + armarNombreCompleto(personal) +
                "? Su cuenta quedará INACTIVA, no podrá iniciar sesión y se conservará su " +
                "historial.");
        if (!confirmoLaBaja) {
            return;
        }
        ResultadoBajaPersonal resultado = null;
        try {
            resultado = personalServicio.darDeBajaPersonal(personal.obtenerIdPersonal(),
                    nombreUsuarioEnSesion);
        } catch (ConfirmacionTransaccionExcepcion excepcion) {
            informarError(MENSAJE_ERROR_AL_CONFIRMAR, excepcion);
        } catch (SQLException excepcion) {
            informarError(MENSAJE_ERROR_DE_BASE_DE_DATOS, excepcion);
        }
        if (resultado != null) {
            procesarResultadoDeBaja(resultado);
        }
        recargarPersonal();
    }

    private void procesarResultadoDeBaja(ResultadoBajaPersonal resultado) {
        switch (resultado) {
            case DADO_DE_BAJA:
                Utilidad.generarAlerta(TITULO_BAJA, MENSAJE_BAJA_REALIZADA,
                        Alert.AlertType.INFORMATION);
                break;
            case PERSONAL_NO_DISPONIBLE:
                Utilidad.generarAlerta(TITULO_BAJA, MENSAJE_CUENTA_NO_ACTIVA,
                        Alert.AlertType.WARNING);
                break;
            case CUENTA_PROPIA:
                Utilidad.generarAlerta(TITULO_BAJA, MENSAJE_CUENTA_PROPIA,
                        Alert.AlertType.WARNING);
                break;
            case TUTOR_CON_ESTUDIANTES:
                Utilidad.generarAlerta(TITULO_BAJA, MENSAJE_ASIGNACIONES_ACTIVAS,
                        Alert.AlertType.WARNING);
                break;
            default:
                break;
        }
    }

    private void recargarPersonal() {
        cargarPersonal();
        if (!hayPersonalParaMostrar) {
            cerrarVentana();
        }
    }

    private void cargarPersonal() {
        hayPersonalParaMostrar = false;
        List<IntegrantePersonal> personalActivo;
        try {
            personalActivo = personalServicio.obtenerPersonalActivo();
        } catch (SQLException excepcion) {
            informarError(MENSAJE_ERROR_AL_CONSULTAR, excepcion);
            return;
        }
        tblPersonal.setItems(FXCollections.observableArrayList(personalActivo));
        hayPersonalParaMostrar = !personalActivo.isEmpty();
        if (!hayPersonalParaMostrar) {
            Utilidad.generarAlerta(TITULO_GESTION, MENSAJE_SIN_PERSONAL,
                    Alert.AlertType.INFORMATION);
        }
    }

    private void configurarColumnas() {
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(
                armarNombreCompleto(celda.getValue())));
        colCorreo.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerCorreo()));
        colRol.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerRol().toString()));
        colAcciones.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(crearBotonesDeAcciones(celda.getValue())));
    }

    private HBox crearBotonesDeAcciones(IntegrantePersonal personal) {
        Button btnEditar = new Button("Editar");
        btnEditar.setStyle(ESTILO_BOTON_PRINCIPAL);
        btnEditar.setOnAction(evento -> editarPersonal(personal));
        Button btnDarDeBaja = new Button("Dar de baja");
        btnDarDeBaja.setOnAction(evento -> darDeBajaPersonal(personal));
        return new HBox(6.0, btnEditar, btnDarDeBaja);
    }

    private String armarNombreCompleto(IntegrantePersonal personal) {
        return (personal.obtenerNombre() + " " + personal.obtenerApellidoPaterno() + " " +
                personal.obtenerApellidoMaterno()).trim();
    }

    private void informarError(String mensaje, SQLException excepcion) {
        REGISTRADOR.log(Level.SEVERE, mensaje, excepcion);
        Utilidad.generarAlerta(TITULO_ERROR, mensaje, Alert.AlertType.ERROR);
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) tblPersonal.getScene().getWindow();
        escenario.close();
    }
}
