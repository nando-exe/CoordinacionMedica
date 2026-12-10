package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.ConstanciaDAO;
import coordinacionmedica.modelo.dao.CursoDAO;
import coordinacionmedica.servicio.ConstanciaServicio;
import coordinacionmedica.servicio.CursoServicio;
import coordinacionmedica.servicio.entidad.Constancia;
import coordinacionmedica.servicio.entidad.Curso;
import coordinacionmedica.utilidad.Navegador;
import coordinacionmedica.utilidad.Utilidad;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @author Mgg12
 */
public class GenerarConstanciaController implements Initializable {

    private static final String SIN_CONSTANCIA = "Sin constancia";

    private CursoServicio cursoServicio;
    private ConstanciaServicio constanciaServicio;
    private FilteredList<Constancia> estudiantesFiltrados;

    @FXML
    private TextField txtBuscarCurso;
    @FXML
    private TableView<Curso> tblCursos;
    @FXML
    private TableColumn<Curso, String> colCurso;
    @FXML
    private TableColumn<Curso, String> colEstadoCurso;
    @FXML
    private Label lblCursoSeleccionado;
    @FXML
    private TextField txtBuscarEstudiante;
    @FXML
    private TableView<Constancia> tblEstudiantes;
    @FXML
    private TableColumn<Constancia, String> colMatricula;
    @FXML
    private TableColumn<Constancia, String> colEstudiante;
    @FXML
    private TableColumn<Constancia, String> colPeriodo;
    @FXML
    private TableColumn<Constancia, String> colConstancia;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        cursoServicio = new CursoServicio(new CursoDAO());
        constanciaServicio = new ConstanciaServicio(new ConstanciaDAO());
        configurarColumnas();
        tblEstudiantes.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        tblCursos.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, cursoSeleccionado) -> cargarEstudiantes(cursoSeleccionado));
        txtBuscarEstudiante.textProperty().addListener(
                (observable, anterior, texto) -> filtrarEstudiantes(texto));
        cargarCursos();
    }

    private void configurarColumnas() {
        colCurso.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerNombre()));
        colEstadoCurso.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerEstaActivo() ? "Activo" : "Inactivo"));
        colMatricula.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerMatricula()));
        colEstudiante.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerNombreEstudiante()));
        colPeriodo.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerPeriodo()));
        colConstancia.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().verificarSiFueGenerada() ?
                celda.getValue().obtenerEstado().toString() : SIN_CONSTANCIA));
    }

    /* Sección: búsqueda de cursos y estudiantes inscritos */
    @FXML
    private void buscarCursos(ActionEvent evento) {
        cargarCursos();
    }

    private void cargarCursos() {
        String nombre = txtBuscarCurso.getText() == null ? "" : txtBuscarCurso.getText().trim();
        try {
            List<Curso> cursos = nombre.isEmpty() ? cursoServicio.obtenerCursos() :
                    cursoServicio.buscarCursosPorNombre(nombre);
            tblCursos.setItems(FXCollections.observableArrayList(cursos));
            if (cursos.isEmpty()) {
                Utilidad.generarAlerta("Sin cursos", "No se encontraron cursos",
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            informarErrorDeConexion();
        }
    }

    private void cargarEstudiantes(Curso curso) {
        estudiantesFiltrados = null;
        tblEstudiantes.setItems(FXCollections.observableArrayList());
        txtBuscarEstudiante.clear();
        if (curso == null) {
            lblCursoSeleccionado.setText("Estudiantes inscritos");
            return;
        }
        lblCursoSeleccionado.setText("Estudiantes inscritos en " + curso.obtenerNombre());
        try {
            List<Constancia> inscritos = constanciaServicio.obtenerConstanciasDelCurso(
                    curso.obtenerIdCurso());
            estudiantesFiltrados = new FilteredList<>(FXCollections.observableArrayList(
                    inscritos));
            tblEstudiantes.setItems(estudiantesFiltrados);
            /* FA03: el curso no tiene estudiantes inscritos */
            if (inscritos.isEmpty()) {
                Utilidad.generarAlerta("Sin estudiantes", "El curso no tiene estudiantes inscritos",
                        Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            informarErrorDeConexion();
        }
    }

    private void filtrarEstudiantes(String texto) {
        if (estudiantesFiltrados == null) {
            return;
        }
        String criterio = texto == null ? "" : texto.trim().toLowerCase();
        estudiantesFiltrados.setPredicate(inscrito -> criterio.isEmpty() ||
                inscrito.obtenerNombreEstudiante().toLowerCase().contains(criterio) ||
                inscrito.obtenerMatricula().toLowerCase().contains(criterio));
    }

    /* Sección: generación de constancias */
    @FXML
    private void generarConstancias(ActionEvent evento) {
        Curso curso = tblCursos.getSelectionModel().getSelectedItem();
        if (curso == null) {
            Utilidad.generarAlerta("Selecciona un curso", "Primero selecciona un curso de la lista",
                    Alert.AlertType.WARNING);
            return;
        }
        List<Constancia> seleccionadas = new ArrayList<>(
                tblEstudiantes.getSelectionModel().getSelectedItems());
        /* FA02: no se selecciono ningun estudiante */
        if (seleccionadas.isEmpty()) {
            Utilidad.generarAlerta("Sin selección", "Seleccione al menos un estudiante",
                    Alert.AlertType.WARNING);
            return;
        }
        List<String> conConstancia = obtenerNombresConConstancia(seleccionadas);
        try {
            List<Constancia> generadas = constanciaServicio.generarConstancias(seleccionadas);
            informarGeneracion(generadas.size(), conConstancia);
            if (generadas.size() == 1) {
                abrirDocumento(generadas.get(0));
            }
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "Error en la conexión de la base de datos. " +
                    "No se generó ninguna constancia, puedes intentarlo de nuevo.",
                    Alert.AlertType.ERROR);
        }
        cargarEstudiantes(curso);
    }

    private List<String> obtenerNombresConConstancia(List<Constancia> seleccionadas) {
        List<String> nombres = new ArrayList<>();
        for (Constancia seleccionada : seleccionadas) {
            if (seleccionada.verificarSiFueGenerada()) {
                nombres.add(seleccionada.obtenerNombreEstudiante());
            }
        }
        return nombres;
    }

    /* La constancia nace pendiente de validar (CU-18); el documento se descarga o imprime
       cuando ya esta validada */
    private void informarGeneracion(int numeroGeneradas, List<String> conConstancia) {
        StringBuilder mensaje = new StringBuilder();
        if (numeroGeneradas > 0) {
            mensaje.append("Constancia generada correctamente (").append(numeroGeneradas)
                    .append("). Queda pendiente de validar; puedes ver la vista previa aquí mismo, ")
                    .append("y deberás validarla en Validar constancias para descargarla o imprimirla.");
        }
        /* FA01: estudiantes que ya tenian constancia del curso */
        if (!conConstancia.isEmpty()) {
            if (mensaje.length() > 0) {
                mensaje.append("\n\n");
            }
            mensaje.append("Ya tenían constancia de este curso: ")
                    .append(String.join(", ", conConstancia))
                    .append(". Para ellos usa Reimprimir.");
        }
        Utilidad.generarAlerta("Generar constancias", mensaje.toString(),
                Alert.AlertType.INFORMATION);
    }

    /* Sección: vista previa y reimpresión de constancias (FA01) */
    @FXML
    private void verVistaPrevia(ActionEvent evento) {
        Constancia seleccionada = tblEstudiantes.getSelectionModel().getSelectedItem();
        int numeroSeleccionados = tblEstudiantes.getSelectionModel().getSelectedItems().size();
        if (seleccionada == null || numeroSeleccionados > 1) {
            Utilidad.generarAlerta("Selecciona un estudiante",
                    "Selecciona un solo estudiante para ver la vista previa de su constancia",
                    Alert.AlertType.WARNING);
            return;
        }
        abrirDocumento(seleccionada);
    }

    @FXML
    private void reimprimirConstancia(ActionEvent evento) {
        Constancia seleccionada = tblEstudiantes.getSelectionModel().getSelectedItem();
        int numeroSeleccionados = tblEstudiantes.getSelectionModel().getSelectedItems().size();
        if (seleccionada == null || numeroSeleccionados > 1) {
            Utilidad.generarAlerta("Selecciona un estudiante",
                    "Selecciona un solo estudiante para reimprimir su constancia",
                    Alert.AlertType.WARNING);
            return;
        }
        if (!seleccionada.verificarSiFueGenerada()) {
            Utilidad.generarAlerta("Sin constancia",
                    "El estudiante todavía no tiene constancia de este curso. Usa Generar.",
                    Alert.AlertType.INFORMATION);
            return;
        }
        if (!seleccionada.verificarSiEstaValidada()) {
            Utilidad.generarAlerta("Constancia pendiente",
                    "La constancia está pendiente de validar. Se podrá descargar o imprimir " +
                    "cuando se valide en Validar constancias.", Alert.AlertType.INFORMATION);
            return;
        }
        abrirDocumento(seleccionada);
    }

    private void abrirDocumento(Constancia constancia) {
        try {
            FXMLLoader cargador = Navegador.cargarVista("ConstanciaDocumentoView");
            ConstanciaDocumentoController controlador = cargador.getController();
            controlador.inicializarConstancia(constancia);
            String tituloVentana = (constancia.obtenerFolio() != null
                    ? "Constancia " + constancia.obtenerFolio()
                    : "Vista previa de constancia");
            Navegador.mostrarVentana(cargador, tituloVentana, tblEstudiantes);
        } catch (IOException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudo generar el documento de la constancia",
                    Alert.AlertType.ERROR);
        }
    }

    /* Sección: cierre y avisos de error */
    @FXML
    private void cancelar(ActionEvent evento) {
        Navegador.cerrarVentana(tblEstudiantes);
    }

    private void informarErrorDeConexion() {
        Utilidad.generarAlerta("Error", "Error en la conexión de la base de datos",
                Alert.AlertType.ERROR);
    }
}
