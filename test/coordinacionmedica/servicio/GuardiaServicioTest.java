package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.enumeracion.CampoGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoBajaGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoModificacionGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroGuardia;
import java.sql.SQLException;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * @author yajseel
 */
public class GuardiaServicioTest {

    private static final String NOMBRE = "Guardia de urgencias";
    private static final String DESCRIPCION = "Atencion en urgencias adultos";
    private static final String HORARIO = "Lunes a viernes 08:00-16:00";

    private GuardiaRepositorioFalso guardiaRepositorio;
    private GuardiaServicio guardiaServicio;

    /* Sección: preparación de cada prueba */
    // Cada prueba empieza con un catalogo de guardias vacio
    @Before
    public void prepararPrueba() {
        guardiaRepositorio = new GuardiaRepositorioFalso();
        guardiaServicio = new GuardiaServicio(guardiaRepositorio);
    }

    /* Sección: datos de ejemplo para las pruebas */
    private Guardia crearGuardia(String nombre, String descripcion, String horario) {
        return new Guardia(0, nombre, descripcion, horario, false);
    }

    private Guardia registrarGuardiaDeEjemplo() throws SQLException {
        Guardia guardia = crearGuardia(NOMBRE, DESCRIPCION, HORARIO);
        guardiaServicio.registrarGuardia(guardia);
        return guardia;
    }

    private Guardia copiarGuardia(Guardia guardia) {
        return new Guardia(guardia.obtenerIdGuardia(), guardia.obtenerNombre(),
                guardia.obtenerDescripcion(), guardia.obtenerHorario(),
                guardia.obtenerEstaActiva());
    }

    /* Sección: CU-16 Registrar guardia */

    @Test
    public void registrarGuardiaCompletaLaGuardaActiva() throws SQLException {
        Guardia guardia = crearGuardia(NOMBRE, DESCRIPCION, HORARIO);

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.REGISTRADA, resultado);
        assertEquals(1, guardiaServicio.obtenerGuardiasActivas().size());
        assertTrue(guardiaRepositorio.obtenerGuardiaAlmacenada(
                guardia.obtenerIdGuardia()).obtenerEstaActiva());
    }

    @Test
    public void registrarGuardiaSinDatosRegresaCamposIncompletos() throws SQLException {
        Guardia guardia = crearGuardia("  ", "", null);

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.CAMPOS_INCOMPLETOS, resultado);
        assertEquals(0, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void obtenerCamposIncompletosIndicaCadaCampoVacio() {
        Guardia guardia = crearGuardia("", DESCRIPCION, " ");

        List<CampoGuardia> camposIncompletos = guardiaServicio.obtenerCamposIncompletos(guardia);

        assertEquals(2, camposIncompletos.size());
        assertTrue(camposIncompletos.contains(CampoGuardia.NOMBRE));
        assertTrue(camposIncompletos.contains(CampoGuardia.HORARIO));
    }

    @Test
    public void registrarGuardiaConMismoNombreYHorarioRegresaDuplicada() throws SQLException {
        registrarGuardiaDeEjemplo();
        Guardia duplicada = crearGuardia(" guardia de URGENCIAS ", "Otra descripcion",
                HORARIO.toUpperCase());

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(duplicada);

        assertEquals(ResultadoRegistroGuardia.GUARDIA_DUPLICADA, resultado);
        assertEquals(1, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void registrarGuardiaConMismoNombreYOtroHorarioLaGuarda() throws SQLException {
        registrarGuardiaDeEjemplo();
        Guardia guardia = crearGuardia(NOMBRE, DESCRIPCION, "Sabado 08:00-14:00");

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.REGISTRADA, resultado);
    }

    @Test
    public void registrarGuardiaIgualAUnaDadaDeBajaLaGuarda() throws SQLException {
        Guardia guardiaAnterior = registrarGuardiaDeEjemplo();
        guardiaServicio.darDeBajaGuardia(guardiaAnterior.obtenerIdGuardia());

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(
                crearGuardia(NOMBRE, DESCRIPCION, HORARIO));

        assertEquals(ResultadoRegistroGuardia.REGISTRADA, resultado);
    }

    @Test
    public void registrarGuardiaQuitaEspaciosSobrantes() throws SQLException {
        Guardia guardia = crearGuardia("  " + NOMBRE + "  ", DESCRIPCION + " ", " " + HORARIO);

        guardiaServicio.registrarGuardia(guardia);

        Guardia guardiaAlmacenada = guardiaRepositorio.obtenerGuardiaAlmacenada(
                guardia.obtenerIdGuardia());
        assertEquals(NOMBRE, guardiaAlmacenada.obtenerNombre());
        assertEquals(DESCRIPCION, guardiaAlmacenada.obtenerDescripcion());
        assertEquals(HORARIO, guardiaAlmacenada.obtenerHorario());
    }

    @Test(expected = SQLException.class)
    public void registrarGuardiaSinConexionLanzaExcepcion() throws SQLException {
        guardiaRepositorio.establecerDebeFallarLaConexion(true);

        guardiaServicio.registrarGuardia(crearGuardia(NOMBRE, DESCRIPCION, HORARIO));
    }

    /* Sección: CU-17 Modificar guardia */

    @Test
    public void modificarGuardiaConCambiosLaActualiza() throws SQLException {
        Guardia original = registrarGuardiaDeEjemplo();
        Guardia modificada = copiarGuardia(original);
        modificada.establecerHorario("Lunes a viernes 16:00-24:00");

        ResultadoModificacionGuardia resultado = guardiaServicio.modificarGuardia(original,
                modificada);

        assertEquals(ResultadoModificacionGuardia.MODIFICADA, resultado);
        assertEquals("Lunes a viernes 16:00-24:00", guardiaRepositorio.obtenerGuardiaAlmacenada(
                original.obtenerIdGuardia()).obtenerHorario());
    }

    @Test
    public void modificarGuardiaSinCambiosRegresaSinCambios() throws SQLException {
        Guardia original = registrarGuardiaDeEjemplo();
        Guardia modificada = copiarGuardia(original);
        modificada.establecerNombre(NOMBRE + "   ");

        ResultadoModificacionGuardia resultado = guardiaServicio.modificarGuardia(original,
                modificada);

        assertEquals(ResultadoModificacionGuardia.SIN_CAMBIOS, resultado);
        assertEquals(1, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void modificarGuardiaConCampoVacioRegresaCamposIncompletos() throws SQLException {
        Guardia original = registrarGuardiaDeEjemplo();
        Guardia modificada = copiarGuardia(original);
        modificada.establecerDescripcion("");

        ResultadoModificacionGuardia resultado = guardiaServicio.modificarGuardia(original,
                modificada);

        assertEquals(ResultadoModificacionGuardia.CAMPOS_INCOMPLETOS, resultado);
    }

    @Test
    public void modificarGuardiaIgualAOtraActivaRegresaDuplicada() throws SQLException {
        registrarGuardiaDeEjemplo();
        Guardia original = crearGuardia("Guardia nocturna", DESCRIPCION, "Diario 20:00-08:00");
        guardiaServicio.registrarGuardia(original);
        Guardia modificada = copiarGuardia(original);
        modificada.establecerNombre(NOMBRE);
        modificada.establecerHorario(HORARIO);

        ResultadoModificacionGuardia resultado = guardiaServicio.modificarGuardia(original,
                modificada);

        assertEquals(ResultadoModificacionGuardia.GUARDIA_DUPLICADA, resultado);
    }

    /* Sección: CU-17 Dar de baja guardia */

    @Test
    public void darDeBajaGuardiaActivaLaQuitaDelCatalogo() throws SQLException {
        Guardia guardia = registrarGuardiaDeEjemplo();

        ResultadoBajaGuardia resultado = guardiaServicio.darDeBajaGuardia(
                guardia.obtenerIdGuardia());

        assertEquals(ResultadoBajaGuardia.DADA_DE_BAJA, resultado);
        assertTrue(guardiaServicio.obtenerGuardiasActivas().isEmpty());
        assertFalse(guardiaRepositorio.obtenerGuardiaAlmacenada(
                guardia.obtenerIdGuardia()).obtenerEstaActiva());
    }

    @Test
    public void darDeBajaGuardiaYaInactivaRegresaNoDisponible() throws SQLException {
        Guardia guardia = registrarGuardiaDeEjemplo();
        guardiaServicio.darDeBajaGuardia(guardia.obtenerIdGuardia());

        ResultadoBajaGuardia resultado = guardiaServicio.darDeBajaGuardia(
                guardia.obtenerIdGuardia());

        assertEquals(ResultadoBajaGuardia.GUARDIA_NO_DISPONIBLE, resultado);
    }

    @Test
    public void darDeBajaGuardiaInexistenteRegresaNoDisponible() throws SQLException {
        ResultadoBajaGuardia resultado = guardiaServicio.darDeBajaGuardia(99);

        assertEquals(ResultadoBajaGuardia.GUARDIA_NO_DISPONIBLE, resultado);
    }
}
