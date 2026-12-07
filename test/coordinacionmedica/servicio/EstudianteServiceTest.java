package coordinacionmedica.servicio;

import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Persona;
import coordinacionmedica.servicio.pojo.Usuario;
import coordinacionmedica.servicio.pojo.enumeraciones.Rol;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de CU03 Consultar estudiante, CU05 Registrar estudiante,
 * CU07 Asignar area y CU08 Asignar tutor.
 *
 * @author andre
 */
public class EstudianteServiceTest {
    private EstudianteRepositoryFalso estudianteRepository;
    private UsuarioRepositoryFalso usuarioRepository;
    private EstudianteService estudianteService;

    @Before
    public void setUp() {
        estudianteRepository = new EstudianteRepositoryFalso();
        usuarioRepository = new UsuarioRepositoryFalso();
        estudianteService = new EstudianteService(estudianteRepository, usuarioRepository);
    }

    private Estudiante crearEstudiante(int id, String nombre, String apellidoPaterno, String matricula) {
        Persona persona = new Persona();
        persona.setNombre(nombre);
        persona.setApellidoPaterno(apellidoPaterno);
        persona.setApellidoMaterno("Garcia");

        Estudiante estudiante = new Estudiante();
        estudiante.setIdEstudiante(id);
        estudiante.setPersona(persona);
        estudiante.setMatricula(matricula);
        estudiante.setAnioResidencia(1);
        estudiante.setFechaNacimiento(LocalDate.of(1999, 5, 14));
        estudiante.setSexo("MASCULINO");
        estudiante.setTelefono("2281234567");
        return estudiante;
    }

    // ------------------------- CU03 Consultar estudiante -------------------------

    @Test
    public void obtenerEstudiantesBuscaConCriterioVacio() throws SQLException {
        estudianteService.obtenerEstudiantes();
        assertEquals("", estudianteRepository.getCriterioRecibido());
    }

    @Test
    public void obtenerEstudiantesRegresaATodos() throws SQLException {
        estudianteRepository.agregarEstudiante(crearEstudiante(1, "Luis", "Ramirez", "S24000001"));
        estudianteRepository.agregarEstudiante(crearEstudiante(2, "Ana", "Lopez", "S24000002"));

        assertEquals(2, estudianteService.obtenerEstudiantes().size());
    }

    @Test
    public void buscarEstudiantePorMatricula() throws SQLException {
        estudianteRepository.agregarEstudiante(crearEstudiante(1, "Luis", "Ramirez", "S24000001"));
        estudianteRepository.agregarEstudiante(crearEstudiante(2, "Ana", "Lopez", "S24000002"));

        List<Estudiante> resultados = estudianteService.buscarEstudiantes("S24000002");
        assertEquals(1, resultados.size());
        assertEquals("Ana", resultados.get(0).getNombre());
    }

    @Test
    public void buscarEstudianteQueNoExisteRegresaListaVacia() throws SQLException {
        estudianteRepository.agregarEstudiante(crearEstudiante(1, "Luis", "Ramirez", "S24000001"));

        assertTrue(estudianteService.buscarEstudiantes("S99999999").isEmpty());
    }

    // ------------------------- CU05 Registrar estudiante -------------------------

    @Test
    public void registrarGeneraElNombreDeUsuario() throws SQLException {
        estudianteService.registrarEstudiante("12345678", crearEstudiante(0, "Juan", "Perez", "S24000050"));

        assertEquals("jperez", estudianteRepository.getUsuarioRegistrado().getNombreUsuario());
    }

    @Test
    public void registrarAgregaNumeroSiElUsuarioYaExiste() throws SQLException {
        usuarioRepository.agregarNombreUsuario("jperez");

        estudianteService.registrarEstudiante("12345678", crearEstudiante(0, "Juan", "Perez", "S24000050"));

        assertEquals("jperez2", estudianteRepository.getUsuarioRegistrado().getNombreUsuario());
    }

    @Test
    public void registrarGuardaLaContraseniaCifrada() throws SQLException {
        estudianteService.registrarEstudiante("12345678", crearEstudiante(0, "Juan", "Perez", "S24000050"));

        String contraseniaGuardada = estudianteRepository.getUsuarioRegistrado().getContrasenia();
        assertNotEquals("12345678", contraseniaGuardada);
        assertEquals(64, contraseniaGuardada.length()); // SHA-256 en hexadecimal
    }

    @Test
    public void registrarCreaUnUsuarioEstudianteActivo() throws SQLException {
        estudianteService.registrarEstudiante("12345678", crearEstudiante(0, "Juan", "Perez", "S24000050"));

        Usuario usuario = estudianteRepository.getUsuarioRegistrado();
        assertEquals(Rol.ESTUDIANTE, usuario.getRol());
        assertTrue(usuario.isEstaActivo());
    }

    @Test
    public void detectaMatriculaRepetida() throws SQLException {
        estudianteRepository.agregarEstudiante(crearEstudiante(1, "Luis", "Ramirez", "S24000001"));

        assertTrue(estudianteService.existeMatricula("S24000001"));
        assertFalse(estudianteService.existeMatricula("S24000099"));
    }

    // --------------------------- CU07 Asignar area ---------------------------

    @Test
    public void asignarAreaGuardaElAreaSeleccionada() throws SQLException {
        assertTrue(estudianteService.asignarArea(1, 3));
        assertEquals(3, estudianteRepository.getIdAreaAsignada());
    }

    // --------------------------- CU08 Asignar tutor ---------------------------

    @Test
    public void asignarTutorGuardaElTutorSeleccionado() throws SQLException {
        assertTrue(estudianteService.asignarTutor(1, 2));
        assertEquals(2, estudianteRepository.getIdTutorAsignado());
    }
}
