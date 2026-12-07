package coordinacionmedica.controlador;

import coordinacionmedica.modelo.dao.CursoDAO;
import coordinacionmedica.modelo.dao.EstudianteDAO;
import coordinacionmedica.modelo.dao.InscripcionDAO;
import coordinacionmedica.modelo.dao.UsuarioDAO;
import coordinacionmedica.servicio.CursoServicio;
import coordinacionmedica.servicio.EstudianteServicio;
import coordinacionmedica.servicio.InscripcionServicio;
import coordinacionmedica.servicio.entidad.Curso;
import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.utilidad.Utilidad;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleObjectProperty;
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
import javafx.stage.Stage;

/**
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

    private CursoServicio cursoServicio;
    private EstudianteServicio estudianteServicio;
    private InscripcionServicio inscripcionServicio;
    private ObservableList<Estudiante> listaEstudiantes;

    /* Sección: inicialización de la pantalla */
    @Override
    public void initialize(URL ubicacion, ResourceBundle recursos) {
        cursoServicio = new CursoServicio(new CursoDAO());
        estudianteServicio = new EstudianteServicio(new EstudianteDAO(), new UsuarioDAO());
        inscripcionServicio = new InscripcionServicio(new InscripcionDAO());
        listaEstudiantes = FXCollections.observableArrayList();

        configurarTabla();
        cargarCursosActivos();
        cargarEstudiantes("");
    }

    /* Sección: configuración y carga de datos */
    private void configurarTabla() {
        colMatricula.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().obtenerMatricula()));
        colAnioResidencia.setCellValueFactory(celda -> new SimpleObjectProperty<>(
                celda.getValue().obtenerAnioResidencia()));
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(
                obtenerNombreCompleto(celda.getValue())));
        colArea.setCellValueFactory(celda -> {
                    Estudiante estudiante = celda.getValue();
                    String area = (estudiante.obtenerArea() != null) ?
                    estudiante.obtenerArea().obtenerNombre() : "Sin area";
                    return new SimpleStringProperty(area);
                });

        tblEstudiantes.setPlaceholder(new Label("No se encontraron estudiantes registrados."));
        tblEstudiantes.setItems(listaEstudiantes);
        tblEstudiantes.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        tblEstudiantes.getSelectionModel().getSelectedItems().addListener(
                (ListChangeListener<Estudiante>) cambio -> lblSeleccionados.setText(
                tblEstudiantes.getSelectionModel().getSelectedItems().size() +
                " estudiante(s) seleccionado(s)"));
    }

    private String obtenerNombreCompleto(Estudiante estudiante) {
        String nombreCompleto = estudiante.obtenerPersona().obtenerNombre() + " " +
                estudiante.obtenerPersona().obtenerApellidoPaterno() + " " +
                estudiante.obtenerPersona().obtenerApellidoMaterno();
        return nombreCompleto.trim();
    }

    private void cargarCursosActivos() {
        try {
            List<Curso> cursos = cursoServicio.obtenerCursosActivos();
            cmbCurso.setItems(FXCollections.observableArrayList(cursos));
            if (!cursos.isEmpty()) {
                cmbCurso.getSelectionModel().selectFirst();
                btnAsignar.setDisable(false);
            } else {
                btnAsignar.setDisable(true);
                Utilidad.generarAlerta("Sin cursos activos",
                        "No existen cursos activos disponibles para asignar.",
                        Alert.AlertType.WARNING);
            }
        } catch (SQLException excepcion) {
            btnAsignar.setDisable(true);
            Utilidad.generarAlerta("Error", "No se pudieron cargar los cursos activos.",
                    Alert.AlertType.ERROR);
        }
    }

    private void cargarEstudiantes(String criterio) {
        try {
            List<Estudiante> estudiantes = estudianteServicio.buscarEstudiantes(
                    criterio != null ? criterio : "");
            listaEstudiantes.setAll(estudiantes);
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error", "No se pudieron cargar los estudiantes.",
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
            Utilidad.generarAlerta("Aviso", "Seleccione un curso activo.",
                    Alert.AlertType.WARNING);
            return;
        }
        if (periodo.isEmpty()) {
            Utilidad.generarAlerta("Aviso", "Ingrese el periodo del curso.",
                    Alert.AlertType.WARNING);
            return;
        }
        /* FA02 - No se seleccionó ningún estudiante */
        if (seleccionados.isEmpty()) {
            Utilidad.generarAlerta("Aviso", "Seleccione al menos un estudiante.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            List<Integer> yaInscritos = inscripcionServicio.obtenerIdsEstudiantesInscritos(
                    curso.obtenerIdCurso(), periodo);
            StringBuilder nombresRepetidos = new StringBuilder();
            for (Estudiante estudiante : seleccionados) {
                if (yaInscritos.contains(estudiante.obtenerIdEstudiante())) {
                    if (nombresRepetidos.length() > 0) {
                        nombresRepetidos.append(", ");
                    }
                    nombresRepetidos.append(obtenerNombreCompleto(estudiante));
                }
            }

            int inscritosNuevos = inscripcionServicio.inscribirEstudiantes(
                    curso.obtenerIdCurso(), periodo, seleccionados);

            /* FA01 - Estudiantes ya inscritos */
            if (nombresRepetidos.length() > 0 && inscritosNuevos == 0) {
                Utilidad.generarAlerta("Estudiantes ya inscritos",
                        "Los siguientes estudiantes ya estan inscritos en el curso:\n" +
                        nombresRepetidos, Alert.AlertType.INFORMATION);
            } else if (nombresRepetidos.length() > 0) {
                Utilidad.generarAlerta("Asignacion parcial",
                        "Se inscribieron " + inscritosNuevos + " estudiante(s) nuevo(s).\n" +
                        "Ya estaban inscritos: " + nombresRepetidos,
                        Alert.AlertType.INFORMATION);
            } else {
                Utilidad.generarAlerta("Exito",
                        "Se asigno el curso a " + inscritosNuevos +
                        " estudiante(s) correctamente.", Alert.AlertType.INFORMATION);
            }
            cerrarVentana();
        } catch (SQLException excepcion) {
            Utilidad.generarAlerta("Error",
                    "Error en la conexion de la base de datos. No se guardaron las " +
                    "asignaciones.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelarOperacion(ActionEvent evento) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) btnCancelar.getScene().getWindow();
        escenario.close();
    }
}
