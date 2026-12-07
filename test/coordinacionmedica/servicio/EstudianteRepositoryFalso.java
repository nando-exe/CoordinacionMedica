package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IEstudianteRepository;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Usuario;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio falso para las pruebas: guarda los estudiantes en una lista
 * y recuerda con que datos lo llamaron.
 *
 * @author andre
 */
public class EstudianteRepositoryFalso implements IEstudianteRepository {
    private final List<Estudiante> estudiantes = new ArrayList<>();
    private String criterioRecibido;
    private Usuario usuarioRegistrado;
    private int idTutorAsignado;
    private int idAreaAsignada;

    public void agregarEstudiante(Estudiante estudiante) {
        estudiantes.add(estudiante);
    }

    public String getCriterioRecibido() {
        return criterioRecibido;
    }

    public Usuario getUsuarioRegistrado() {
        return usuarioRegistrado;
    }

    public int getIdTutorAsignado() {
        return idTutorAsignado;
    }

    public int getIdAreaAsignada() {
        return idAreaAsignada;
    }

    @Override
    public Optional<Estudiante> obtenerEstudiante(int idEstudiante) {
        for (Estudiante estudiante : estudiantes) {
            if (estudiante.getIdEstudiante() == idEstudiante) {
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
            if (estudiante.getMatricula().contains(criterio)
                    || estudiante.getPersona().getNombre().contains(criterio)) {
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
    public boolean existeMatricula(String matricula) {
        for (Estudiante estudiante : estudiantes) {
            if (estudiante.getMatricula().equals(matricula)) {
                return true;
            }
        }
        return false;
    }
}
