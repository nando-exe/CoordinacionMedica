package coordinacionmedica.controlador;

import coordinacionmedica.modelo.correo.CorreoSimulado;
import coordinacionmedica.modelo.dao.IntegrantePersonalDAO;
import coordinacionmedica.servicio.PersonalServicio;
import coordinacionmedica.servicio.entidad.IntegrantePersonal;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoBajaPersonal;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * @author yajseel
 */
public class ListadoPersonalController implements Initializable {

    private static final String ESTILO_BOTON_PRINCIPAL =
            "-fx-background-color: #424242; -fx-text-fill: white;";
    private static final String ESTILO_BOTON_BAJA =
            "-fx-background-color: #8e2424; -fx-text-fill: white;";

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

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        // El correo es simulado; para enviar correos reales solo se cambia CorreoSimulado
        personalServicio = new PersonalServicio(new IntegrantePersonalDAO(), new CorreoSimulado());
        configurarColumnas();
        cargarPersonal();
    }

    // Se necesita la cuenta en sesion para impedir que la Coordinadora
    // se de de baja a si misma
    public void inicializarSesion(String nombreUsuarioEnSesion) {
        this.nombreUsuarioEnSesion = nombreUsuarioEnSesion;
    }

    // Se consulta antes de mostrar la ventana para no abrir un listado vacio;
    // el aviso ya se dio al cargar
    public boolean verificarSiHayPersonalParaMostrar() {
        return hayPersonalParaMostrar;
    }

    /* Sección: acciones de cada integrante del catálogo */
    private void editarPersonal(IntegrantePersonal personal) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("GestionarPersonalView");
            GestionarPersonalController controlador = cargador.getController();
            controlador.inicializarEdicion(personal);
            Navegador.mostrarVentana(cargador, "Modificar personal", tblPersonal);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo abrir la pantalla de edición.",
                    Alert.AlertType.ERROR);
        }
        recargarPersonal();
    }

    private void darDeBajaPersonal(IntegrantePersonal personal) {
        if (!confirmarBaja(personal)) {
            return;
        }
        try {
            procesarResultadoDeBaja(personalServicio.darDeBajaPersonal(
                    personal.obtenerIdPersonal(), nombreUsuarioEnSesion));
        } catch (ConfirmacionTransaccionExcepcion excepcion) {
            Utilidad.generarAlerta("Error",
                    "No se pudo confirmar la operación. Los cambios fueron revertidos.",
                    Alert.AlertType.ERROR);
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error",
                    "Error de base de datos. La operación no fue realizada.",
                    Alert.AlertType.ERROR);
        }
        recargarPersonal();
    }

    private boolean confirmarBaja(IntegrantePersonal personal) {
        ButtonType botonCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType botonDarDeBaja = new ButtonType("Dar de baja", ButtonBar.ButtonData.OK_DONE);
        Alert confirmacion = new Alert(Alert.AlertType.NONE, "", botonCancelar, botonDarDeBaja);
        confirmacion.setTitle("Dar de baja personal");
        confirmacion.setHeaderText("Dar de baja personal");
        confirmacion.setContentText("¿Desea dar de baja a " + armarNombreCompleto(personal) +
                "? Su cuenta quedará INACTIVA, no podrá iniciar sesión y se conservará su " +
                "historial.");
        confirmacion.getDialogPane().lookupButton(botonDarDeBaja).setStyle(ESTILO_BOTON_BAJA);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        return respuesta.isPresent() && respuesta.get() == botonDarDeBaja;
    }

    private void procesarResultadoDeBaja(ResultadoBajaPersonal resultado) {
        switch (resultado) {
            case DADO_DE_BAJA:
                Utilidad.generarAlerta("Baja de personal", "Baja realizada con éxito",
                        Alert.AlertType.INFORMATION);
                break;
            case PERSONAL_NO_DISPONIBLE:
                Utilidad.generarAlerta("Personal no disponible",
                        "La cuenta ya no está activa.", Alert.AlertType.WARNING);
                break;
            case CUENTA_PROPIA:
                Utilidad.generarAlerta("Operación no permitida",
                        "No puedes dar de baja tu propia cuenta.", Alert.AlertType.WARNING);
                break;
            case TUTOR_CON_ESTUDIANTES:
                Utilidad.generarAlerta("Asignaciones activas",
                        "Deben reasignarse las responsabilidades (estudiantes asignados) " +
                        "antes de la baja.", Alert.AlertType.WARNING);
                break;
            default:
                break;
        }
    }

    /* Sección: carga del catálogo de personal */
    // Despues de editar o dar de baja, el listado se refresca y puede quedar vacio
    private void recargarPersonal() {
        cargarPersonal();
        if (!hayPersonalParaMostrar) {
            cerrarVentana();
        }
    }

    private void cargarPersonal() {
        hayPersonalParaMostrar = false;
        try {
            List<IntegrantePersonal> personalActivo = personalServicio.obtenerPersonalActivo();
            tblPersonal.setItems(FXCollections.observableArrayList(personalActivo));
            hayPersonalParaMostrar = !personalActivo.isEmpty();
            if (!hayPersonalParaMostrar) {
                Utilidad.generarAlerta("Gestión de personal", "No hay personal activo",
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error",
                    "Error de base de datos. No se pudo consultar el listado de personal.",
                    Alert.AlertType.ERROR);
        }
    }

    private void configurarColumnas() {
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(
                armarNombreCompleto(celda.getValue())));
        colCorreo.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerCorreo()));
        colRol.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().obtenerRol().toString()));
        // Una celda cuyo valor es un nodo lo dibuja tal cual, así cada fila trae sus botones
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

    private void cerrarVentana() {
        Stage escenario = (Stage) tblPersonal.getScene().getWindow();
        escenario.close();
    }
}
