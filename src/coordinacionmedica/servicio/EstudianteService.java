/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IEstudianteRepository;
import coordinacionmedica.servicio.interfaz.IUsuarioRepository;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Persona;
import coordinacionmedica.servicio.pojo.Usuario;
import coordinacionmedica.servicio.pojo.enumeraciones.Rol;
import coordinacionmedica.utilidades.GeneradorNombreUsuario;
import coordinacionmedica.utilidades.Utilidades;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author andre
 */
public class EstudianteService {
    private final IEstudianteRepository estudianteRepository;
    private final IUsuarioRepository usuarioRepository;

    public EstudianteService(IEstudianteRepository estudianteRepository,
                             IUsuarioRepository usuarioRepository) {
        this.estudianteRepository = estudianteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Optional<Estudiante> obtenerEstudiante(int idEstudiante) throws SQLException {
        return estudianteRepository.obtenerEstudiante(idEstudiante);
    }

    public Optional<Estudiante> obtenerEstudiantePorIdPersona(int idPersona) throws SQLException {
        return estudianteRepository.obtenerEstudiantePorIdPersona(idPersona);
    }

    public boolean asignarTutor(int idEstudiante, int idTutor) throws SQLException {
        return estudianteRepository.asignarTutor(idEstudiante, idTutor);
    }

    public List<Estudiante> buscarEstudiantes(String criterio) throws SQLException {
        return estudianteRepository.buscarEstudiantes(criterio);
    }

    public boolean asignarArea(int idEstudiante, int idArea) throws SQLException {
        return estudianteRepository.asignarArea(idEstudiante, idArea);
    }

    public boolean existeMatricula(String matricula) throws SQLException {
        return estudianteRepository.existeMatricula(matricula);
    }

    /**
     * Registra al estudiante junto con su usuario y su persona. El nombre de usuario
     * se genera (jperez, jperez2...) y la contrasenia se guarda cifrada.
     *
     * @param contrasenia contrasenia capturada por la coordinadora, sin cifrar
     * @param estudiante datos del estudiante, con su persona (nombre y apellidos)
     * @return el estudiante con los ids generados; el nombre de usuario se consulta
     *         con UsuarioService.obtenerNombreUsuario(persona.getIdUsuario())
     */
    public Estudiante registrarEstudiante(String contrasenia, Estudiante estudiante) throws SQLException {
        Persona persona = estudiante.getPersona();
        String base = GeneradorNombreUsuario.generarBase(persona.getNombre(),
                persona.getApellidoPaterno(), persona.getApellidoMaterno());
        List<String> existentes = usuarioRepository.obtenerNombresUsuarioSimilares(base);

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(GeneradorNombreUsuario.siguienteDisponible(base, existentes));
        usuario.setContrasenia(Utilidades.generarCifradoSHA256(contrasenia));
        usuario.setRol(Rol.ESTUDIANTE);
        usuario.setEstaActivo(true);
        usuario.setPersona(persona);

        return estudianteRepository.registrarEstudiante(usuario, estudiante);
    }
}
