package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.Constancia;
import coordinacionmedica.servicio.entidad.enumeracion.EstadoValidacionConstancia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoValidacionConstancia;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * @author yajseel
 */
public class ConstanciaServicioTest {

    private static final int ID_CURSO = 1;

    private ConstanciaRepositorioFalso constanciaRepositorio;
    private ConstanciaServicio constanciaServicio;
    private Constancia sinConstancia;
    private Constancia pendiente;
    private Constancia validada;

    /* Sección: preparación de cada prueba */
    // Cada prueba empieza con tres inscritos: sin constancia, pendiente y validada
    @Before
    public void prepararPrueba() {
        constanciaRepositorio = new ConstanciaRepositorioFalso();
        sinConstancia = constanciaRepositorio.agregarInscripcion(1, null);
        pendiente = constanciaRepositorio.agregarInscripcion(2,
                EstadoValidacionConstancia.PENDIENTE_DE_VALIDAR);
        validada = constanciaRepositorio.agregarInscripcion(3,
                EstadoValidacionConstancia.VALIDADA);
        constanciaServicio = new ConstanciaServicio(constanciaRepositorio);
    }

    /* Sección: CU-15 Generar constancias */

    @Test
    public void obtenerConstanciasDelCursoRegresaATodosLosInscritos() throws SQLException {
        List<Constancia> inscritos = constanciaServicio.obtenerConstanciasDelCurso(ID_CURSO);

        assertEquals(3, inscritos.size());
    }

    @Test
    public void generarConstanciaLaDejaPendienteConFolioYFechaDeHoy() throws SQLException {
        List<Constancia> generadas = constanciaServicio.generarConstancias(
                Arrays.asList(sinConstancia));

        assertEquals(1, generadas.size());
        assertTrue(sinConstancia.verificarSiFueGenerada());
        assertEquals(EstadoValidacionConstancia.PENDIENTE_DE_VALIDAR,
                sinConstancia.obtenerEstado());
        assertEquals("CONS-0001", sinConstancia.obtenerFolio());
        assertEquals(LocalDate.now().toString(), sinConstancia.obtenerFechaEmision());
    }

    @Test
    public void generarConstanciasSoloCreaLasDeQuienNoTenia() throws SQLException {
        List<Constancia> generadas = constanciaServicio.generarConstancias(
                Arrays.asList(sinConstancia, pendiente, validada));

        assertEquals(1, generadas.size());
        assertEquals(1, constanciaRepositorio.obtenerNumeroDeRegistros());
        assertEquals(EstadoValidacionConstancia.VALIDADA, validada.obtenerEstado());
    }

    @Test
    public void generarConstanciasDeQuienesYaTienenNoGuardaNada() throws SQLException {
        List<Constancia> generadas = constanciaServicio.generarConstancias(
                Arrays.asList(pendiente, validada));

        assertTrue(generadas.isEmpty());
        assertEquals(0, constanciaRepositorio.obtenerNumeroDeRegistros());
    }

    @Test(expected = SQLException.class)
    public void generarConstanciasSinConexionLanzaExcepcion() throws SQLException {
        constanciaRepositorio.establecerDebeFallarLaConexion(true);

        constanciaServicio.generarConstancias(Arrays.asList(sinConstancia));
    }

    @Test
    public void generarConstanciasSinConexionNoLasMarcaComoGeneradas() {
        constanciaRepositorio.establecerDebeFallarLaConexion(true);
        try {
            constanciaServicio.generarConstancias(Arrays.asList(sinConstancia));
        } catch (SQLException excepcion) {
            assertFalse(sinConstancia.verificarSiFueGenerada());
        }
    }

    @Test
    public void generarFolioUsaElIdentificadorDeLaInscripcion() {
        assertEquals("CONS-0042", constanciaServicio.generarFolio(42));
    }

    /* Sección: CU-18 Validar constancia */

    @Test
    public void obtenerConstanciasPendientesSoloRegresaLasPendientes() throws SQLException {
        List<Constancia> pendientes = constanciaServicio.obtenerConstanciasPendientes();

        assertEquals(1, pendientes.size());
        assertEquals(pendiente.obtenerIdConstancia(), pendientes.get(0).obtenerIdConstancia());
    }

    @Test
    public void validarConstanciaPendienteLaDejaValidada() throws SQLException {
        ResultadoValidacionConstancia resultado = constanciaServicio.validarConstancia(
                pendiente.obtenerIdConstancia());

        assertEquals(ResultadoValidacionConstancia.VALIDADA, resultado);
        assertTrue(pendiente.verificarSiEstaValidada());
        assertTrue(constanciaServicio.obtenerConstanciasPendientes().isEmpty());
    }

    @Test
    public void validarConstanciaYaValidadaRegresaNoPendiente() throws SQLException {
        ResultadoValidacionConstancia resultado = constanciaServicio.validarConstancia(
                validada.obtenerIdConstancia());

        assertEquals(ResultadoValidacionConstancia.CONSTANCIA_NO_PENDIENTE, resultado);
        assertEquals(0, constanciaRepositorio.obtenerNumeroDeValidaciones());
    }

    @Test
    public void validarConstanciaDosVecesSoloLaValidaUnaVez() throws SQLException {
        constanciaServicio.validarConstancia(pendiente.obtenerIdConstancia());

        ResultadoValidacionConstancia resultado = constanciaServicio.validarConstancia(
                pendiente.obtenerIdConstancia());

        assertEquals(ResultadoValidacionConstancia.CONSTANCIA_NO_PENDIENTE, resultado);
        assertEquals(1, constanciaRepositorio.obtenerNumeroDeValidaciones());
    }

    @Test
    public void validarConstanciaInexistenteRegresaNoPendiente() throws SQLException {
        ResultadoValidacionConstancia resultado = constanciaServicio.validarConstancia(99);

        assertEquals(ResultadoValidacionConstancia.CONSTANCIA_NO_PENDIENTE, resultado);
    }
}
