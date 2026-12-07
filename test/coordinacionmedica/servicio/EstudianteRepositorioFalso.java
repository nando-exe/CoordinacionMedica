package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IEstudianteRepositorio;
import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Usuario;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author andre
 */
public class EstudianteRepositorioFalso implements IEstudianteRepositorio {
    private final List<Estudiante> estudiantes = new ArrayList<>();
    private String criterioRecibido;
    private Usuario usuarioRegistrado;
    private int idTutorAsignado;
    private int idAreaAsignada;

    /* Sección: control del repositorio falso desde las pruebas */
    public void agregarEstudiante(Estudiante estudiante) {
        estudiantes.add(estudiante);
    }

    public String obtenerCriterioRecibido() {
        return criterioRecibido;
    }

    public Usuario obtenerUsuarioRegistrado() {
        return usuarioRegistrado;
    }

    public int obtenerIdTutorAsignado() {
        return idTutorAsignado;
    }

    public int obtenerIdAreaAsignada() {
        return idAreaAsignada;
    }

    /* Sección: implementación en memoria del repositorio */
    @Override
    public Optional<Estudiante> obtenerEstudiante(int idEstudiante) {
        for (Estudiante estudiante : estudiantes) {
            if (estudiante.obtenerIdEstudiante() == idEstudiante) {
                return Optional.of(estudiante);
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Estudiante> obtenerEstudiantePorIdPersona(int idPersona) {
        return Optional.empty();
    }

    @Override
    public boolean asignarTutor(int idEstudiante, int idTutor) {
        idTutorAsignado = idTutor;
        return true;
    }

    @Override
    public List<Estudiante> buscarEstudiantes(String criterio) {
        criterioRecibido = criterio;
        List<Estudiante> resultados = new ArrayList<>();
        for (Estudiante estudiante : estudiantes) {
            if (estudiante.obtenerMatricula().contains(criterio) ||
                    estudiante.obtenerPersona().obtenerNombre().contains(criterio)) {
                resultados.add(estudiante);
            }
        }
        return resultados;
    }

    @Override
    public boolean asignarArea(int idEstudiante, int idArea) {
        idAreaAsignada = idArea;
        return true;
    }

    @Override
    public Estudiante registrarEstudiante(Usuario usuario, Estudiante estudiante) {
        usuarioRegistrado = usuario;
        estudiantes.add(estudiante);
        return estudiante;
    }

    @Override
    public boolean verificarSiExisteMatricula(String matricula) {
        for (Estudiante estudiante : estudiantes) {
            if (estudiante.obtenerMatricula().equals(matricula)) {
                return true;
            }
        }
        return false;
    }
}
