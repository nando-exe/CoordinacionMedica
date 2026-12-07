package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.CursoDAO;
import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.InscripcionDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.CursoService;
import coordinacionmedica.servicio.EstudianteService;
import coordinacionmedica.servicio.InscripcionService;
import coordinacionmedica.servicio.pojo.Curso;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.utilidades.Utilidades;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

/**
 * Controlador para asignar uno o varios estudiantes a un curso activo (CU-12).
 *
 * @author Mgg12
 */
public class AsignarCursoController implements Initializable {

    @FXML
    private ComboBox<Curso> cmbCurso;
    @FXML
    private TextField txtPeriodo;
    @FXML
    private TextField txtBuscarEstudiante;
    @FXML
    private Button btnBuscar;
    @FXML
    private TableView<Estudiante> tblEstudiantes;
    @FXML
    private TableColumn<Estudiante, String> colMatricula;
    @FXML
    private TableColumn<Estudiante, String> colNombre;
    @FXML
    private TableColumn<Estudiante, Integer> colAnioResidencia;
    @FXML
    private TableColumn<Estudiante, String> colArea;
    @FXML
    private Label lblSeleccionados;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnAsignar;

    private CursoService cursoService;
    private EstudianteService estudianteService;
    private InscripcionService inscripcionService;
    private ObservableList<Estudiante> listaEstudiantes;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        cursoService = new CursoService(new CursoDAO());
        estudianteService = new EstudianteService(new EstudianteDAO(), new UsuarioDAO());
        inscripcionService = new InscripcionService(new InscripcionDAO());
        listaEstudiantes = FXCollections.observableArrayList();

        configurarTabla();
        cargarCursosActivos();
        cargarEstudiantes("");
    }

    /* Sección: configuración y carga de datos */
    private void configurarTabla() {
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colAnioResidencia.setCellValueFactory(new PropertyValueFactory<>("anioResidencia"));
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(
                obtenerNombreCompleto(celda.getValue())));
        colArea.setCellValueFactory(celda -> {
            Estudiante estudiante = celda.getValue();
            String area = (estudiante.getArea() != null)
                    ? estudiante.getArea().getNombre() : "Sin area";
            return new SimpleStringProperty(area);
        });

        tblEstudiantes.setPlaceholder(new Label("No se encontraron estudiantes registrados."));
        tblEstudiantes.setItems(listaEstudiantes);
        tblEstudiantes.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        tblEstudiantes.getSelectionModel().getSelectedItems().addListener(
                (ListChangeListener<Estudiante>) cambio -> lblSeleccionados.setText(
                        tblEstudiantes.getSelectionModel().getSelectedItems().size()
                        + " estudiante(s) seleccionado(s)"));
    }

    private String obtenerNombreCompleto(Estudiante estudiante) {
        String nombreCompleto = estudiante.getPersona().getNombre() + " "
                + estudiante.getPersona().getApellidoPaterno() + " "
                + estudiante.getPersona().getApellidoMaterno();
        return nombreCompleto.trim();
    }

    private void cargarCursosActivos() {
        try {
            List<Curso> cursos = cursoService.obtenerCursosActivos();
            cmbCurso.setItems(FXCollections.observableArrayList(cursos));
            if (!cursos.isEmpty()) {
                cmbCurso.getSelectionModel().selectFirst();
                btnAsignar.setDisable(false);
            } else {
                btnAsignar.setDisable(true);
                Utilidades.generarAlerta("Sin cursos activos",
                        "No existen cursos activos disponibles para asignar.",
                        Alert.AlertType.WARNING);
            }
        } catch (SQLException excepcion) {
            btnAsignar.setDisable(true);
            Utilidades.generarAlerta("Error", "No se pudieron cargar los cursos activos.",
                    Alert.AlertType.ERROR);
        }
    }

    private void cargarEstudiantes(String criterio) {
        try {
            List<Estudiante> estudiantes = estudianteService.buscarEstudiantes(
                    criterio != null ? criterio : "");
            listaEstudiantes.setAll(estudiantes);
        } catch (SQLException excepcion) {
            Utilidades.generarAlerta("Error", "No se pudieron cargar los estudiantes.",
                    Alert.AlertType.ERROR);
        }
    }

    /* Sección: asignación de estudiantes al curso */
    @FXML
    private void buscarEstudiantes(ActionEvent evento) {
        cargarEstudiantes(txtBuscarEstudiante.getText());
    }

    @FXML
    private void asignarCurso(ActionEvent evento) {
        Curso curso = cmbCurso.getValue();
        String periodo = txtPeriodo.getText() != null ? txtPeriodo.getText().trim() : "";
        List<Estudiante> seleccionados = new ArrayList<>(
                tblEstudiantes.getSelectionModel().getSelectedItems());

        if (curso == null) {
            Utilidades.generarAlerta("Aviso", "Seleccione un curso activo.",
                    Alert.AlertType.WARNING);
            return;
        }
        if (periodo.isEmpty()) {
            Utilidades.generarAlerta("Aviso", "Ingrese el periodo del curso.",
                    Alert.AlertType.WARNING);
            return;
        }
        /* FA02 - No se seleccionó ningún estudiante */
        if (seleccionados.isEmpty()) {
            Utilidades.generarAlerta("Aviso", "Seleccione al menos un estudiante.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            List<Integer> yaInscritos = inscripcionService.obtenerIdsEstudiantesInscritos(
                    curso.getIdCurso(), periodo);
            StringBuilder nombresRepetidos = new StringBuilder();
            for (Estudiante estudiante : seleccionados) {
                if (yaInscritos.contains(estudiante.getIdEstudiante())) {
                    if (nombresRepetidos.length() > 0) {
                        nombresRepetidos.append(", ");
                    }
                    nombresRepetidos.append(obtenerNombreCompleto(estudiante));
                }
            }

            int inscritosNuevos = inscripcionService.inscribirEstudiantes(
                    curso.getIdCurso(), periodo, seleccionados);

            /* FA01 - Estudiantes ya inscritos */
            if (nombresRepetidos.length() > 0 && inscritosNuevos == 0) {
                Utilidades.generarAlerta("Estudiantes ya inscritos",
                        "Los siguientes estudiantes ya estan inscritos en el curso:\n"
                        + nombresRepetidos, Alert.AlertType.INFORMATION);
            } else if (nombresRepetidos.length() > 0) {
                Utilidades.generarAlerta("Asignacion parcial",
                        "Se inscribieron " + inscritosNuevos + " estudiante(s) nuevo(s).\n"
                        + "Ya estaban inscritos: " + nombresRepetidos,
                        Alert.AlertType.INFORMATION);
            } else {
                Utilidades.generarAlerta("Exito",
                        "Se asigno el curso a " + inscritosNuevos
                        + " estudiante(s) correctamente.", Alert.AlertType.INFORMATION);
            }
        } catch (SQLException excepcion) {
            Utilidades.generarAlerta("Error",
                    "Error en la conexion de la base de datos. No se guardaron las "
                    + "asignaciones.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelarOperacion(ActionEvent evento) {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
