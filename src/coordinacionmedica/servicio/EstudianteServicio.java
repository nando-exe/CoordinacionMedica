package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IEstudianteRepositorio;
import coordinacionmedica.servicio.interfaz.IUsuarioRepositorio;
import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Persona;
import coordinacionmedica.servicio.entidad.Usuario;
import coordinacionmedica.servicio.entidad.enumeracion.Rol;
import coordinacionmedica.utilidad.GeneradorNombreUsuario;
import coordinacionmedica.utilidad.Cifrador;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * @author andre
 */
public class EstudianteServicio {
    private final IEstudianteRepositorio estudianteRepositorio;
    private final IUsuarioRepositorio usuarioRepositorio;

    public EstudianteServicio(IEstudianteRepositorio estudianteRepositorio,
            IUsuarioRepositorio usuarioRepositorio) {
        this.estudianteRepositorio = estudianteRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    /* Sección: consulta, búsqueda y asignación de tutor y área */
    public Optional<Estudiante> obtenerEstudiante(int idEstudiante) throws SQLException {
        return estudianteRepositorio.obtenerEstudiante(idEstudiante);
    }

    public Optional<Estudiante> obtenerEstudiantePorIdPersona(int idPersona) throws SQLException {
        return estudianteRepositorio.obtenerEstudiantePorIdPersona(idPersona);
    }

    public boolean asignarTutor(int idEstudiante, int idTutor) throws SQLException {
        return estudianteRepositorio.asignarTutor(idEstudiante, idTutor);
    }
    // Si el campo de busqueda esta vacio, se regresan todos los estudiantes registrados
    public List<Estudiante> buscarEstudiantes(String criterio) throws SQLException {
        return estudianteRepositorio.buscarEstudiantes(criterio);
    }

    public List<Estudiante> obtenerEstudiantes() throws SQLException {
        return estudianteRepositorio.buscarEstudiantes("");
    }

    public boolean asignarArea(int idEstudiante, int idArea) throws SQLException {
        return estudianteRepositorio.asignarArea(idEstudiante, idArea);
    }

    /* Sección: registro de estudiantes */
    public boolean verificarSiExisteMatricula(String matricula) throws SQLException {
        return estudianteRepositorio.verificarSiExisteMatricula(matricula);
    }
    public Estudiante registrarEstudiante(String contrasenia,
            Estudiante estudiante) throws SQLException {
        Persona persona = estudiante.obtenerPersona();
        String base = GeneradorNombreUsuario.generarBase(persona.obtenerNombre(),
                persona.obtenerApellidoPaterno(), persona.obtenerApellidoMaterno());
        List<String> existentes = usuarioRepositorio.obtenerNombresUsuarioSimilares(base);

        Usuario usuario = new Usuario();
        usuario.establecerNombreUsuario(GeneradorNombreUsuario.obtenerSiguienteDisponible(base,
                existentes));
        usuario.establecerContrasenia(Cifrador.generarCifradoSHA256(contrasenia));
        usuario.establecerRol(Rol.ESTUDIANTE);
        usuario.establecerEstaActivo(true);
        usuario.establecerPersona(persona);

        return estudianteRepositorio.registrarEstudiante(usuario, estudiante);
    }
}
