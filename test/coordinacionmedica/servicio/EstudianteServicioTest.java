package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Persona;
import coordinacionmedica.servicio.entidad.Usuario;
import coordinacionmedica.servicio.entidad.enumeracion.Rol;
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
 * @author andre
 */
public class EstudianteServicioTest {
    private EstudianteRepositorioFalso estudianteRepositorio;
    private UsuarioRepositorioFalso usuarioRepositorio;
    private EstudianteServicio estudianteServicio;

    /* Sección: preparación de cada prueba */
    @Before
    public void prepararPrueba() {
        estudianteRepositorio = new EstudianteRepositorioFalso();
        usuarioRepositorio = new UsuarioRepositorioFalso();
        estudianteServicio = new EstudianteServicio(estudianteRepositorio, usuarioRepositorio);
    }

    /* Sección: datos de ejemplo para las pruebas */
    private Estudiante crearEstudiante(int id, String nombre, String apellidoPaterno,
            String matricula) {
        Persona persona = new Persona();
        persona.establecerNombre(nombre);
        persona.establecerApellidoPaterno(apellidoPaterno);
        persona.establecerApellidoMaterno("Garcia");

        Estudiante estudiante = new Estudiante();
        estudiante.establecerIdEstudiante(id);
        estudiante.establecerPersona(persona);
        estudiante.establecerMatricula(matricula);
        estudiante.establecerAnioResidencia(1);
        estudiante.establecerFechaNacimiento(LocalDate.of(1999, 5, 14));
        estudiante.establecerSexo("MASCULINO");
        estudiante.establecerTelefono("2281234567");
        return estudiante;
    }

    /* Sección: CU03 Consultar estudiante */

    @Test
    public void obtenerEstudiantesBuscaConCriterioVacio() throws SQLException {
        estudianteServicio.obtenerEstudiantes();
        assertEquals("", estudianteRepositorio.obtenerCriterioRecibido());
    }

    @Test
    public void obtenerEstudiantesRegresaATodos() throws SQLException {
        estudianteRepositorio.agregarEstudiante(crearEstudiante(1, "Luis", "Ramirez", "S24000001"));
        estudianteRepositorio.agregarEstudiante(crearEstudiante(2, "Ana", "Lopez", "S24000002"));

        assertEquals(2, estudianteServicio.obtenerEstudiantes().size());
    }

    @Test
    public void buscarEstudiantePorMatricula() throws SQLException {
        estudianteRepositorio.agregarEstudiante(crearEstudiante(1, "Luis", "Ramirez", "S24000001"));
        estudianteRepositorio.agregarEstudiante(crearEstudiante(2, "Ana", "Lopez", "S24000002"));

        List<Estudiante> resultados = estudianteServicio.buscarEstudiantes("S24000002");
        assertEquals(1, resultados.size());
        assertEquals("Ana", resultados.get(0).obtenerNombre());
    }

    @Test
    public void buscarEstudianteQueNoExisteRegresaListaVacia() throws SQLException {
        estudianteRepositorio.agregarEstudiante(crearEstudiante(1, "Luis", "Ramirez", "S24000001"));

        assertTrue(estudianteServicio.buscarEstudiantes("S99999999").isEmpty());
    }

    /* Sección: CU05 Registrar estudiante */

    @Test
    public void registrarGeneraElNombreDeUsuario() throws SQLException {
        estudianteServicio.registrarEstudiante("12345678", crearEstudiante(0, "Juan", "Perez",
                "S24000050"));

        assertEquals("jperez",
                estudianteRepositorio.obtenerUsuarioRegistrado().obtenerNombreUsuario());
    }

    @Test
    public void registrarAgregaNumeroSiElUsuarioYaExiste() throws SQLException {
        usuarioRepositorio.agregarNombreUsuario("jperez");

        estudianteServicio.registrarEstudiante("12345678", crearEstudiante(0, "Juan", "Perez",
                "S24000050"));

        assertEquals("jperez2",
                estudianteRepositorio.obtenerUsuarioRegistrado().obtenerNombreUsuario());
    }

    @Test
    public void registrarGuardaLaContraseniaCifrada() throws SQLException {
        estudianteServicio.registrarEstudiante("12345678", crearEstudiante(0, "Juan", "Perez",
                "S24000050"));

        String contraseniaGuardada =
                estudianteRepositorio.obtenerUsuarioRegistrado().obtenerContrasenia();
        assertNotEquals("12345678", contraseniaGuardada);
        // SHA-256 en hexadecimal mide 64 caracteres
        assertEquals(64, contraseniaGuardada.length());
    }

    @Test
    public void registrarCreaUnUsuarioEstudianteActivo() throws SQLException {
        estudianteServicio.registrarEstudiante("12345678", crearEstudiante(0, "Juan", "Perez",
                "S24000050"));

        Usuario usuario = estudianteRepositorio.obtenerUsuarioRegistrado();
        assertEquals(Rol.ESTUDIANTE, usuario.obtenerRol());
        assertTrue(usuario.obtenerEstaActivo());
    }

    @Test
    public void detectaMatriculaRepetida() throws SQLException {
        estudianteRepositorio.agregarEstudiante(crearEstudiante(1, "Luis", "Ramirez", "S24000001"));

        assertTrue(estudianteServicio.verificarSiExisteMatricula("S24000001"));
        assertFalse(estudianteServicio.verificarSiExisteMatricula("S24000099"));
    }

    /* Sección: CU07 Asignar area */

    @Test
    public void asignarAreaGuardaElAreaSeleccionada() throws SQLException {
        assertTrue(estudianteServicio.asignarArea(1, 3));
        assertEquals(3, estudianteRepositorio.obtenerIdAreaAsignada());
    }

    /* Sección: CU08 Asignar tutor */

    @Test
    public void asignarTutorGuardaElTutorSeleccionado() throws SQLException {
        assertTrue(estudianteServicio.asignarTutor(1, 2));
        assertEquals(2, estudianteRepositorio.obtenerIdTutorAsignado());
    }
}
