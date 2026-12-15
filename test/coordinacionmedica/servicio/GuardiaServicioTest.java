package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.BloqueHorario;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.enumeracion.CampoGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoBajaGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoModificacionGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroGuardia;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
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
    private static final List<DiaSemana> DIAS = Arrays.asList(DiaSemana.LUNES,
            DiaSemana.MIERCOLES, DiaSemana.VIERNES);
    private static final LocalTime INICIO = LocalTime.of(10, 0);
    private static final LocalTime FIN = LocalTime.of(12, 0);

    private GuardiaRepositorioFalso guardiaRepositorio;
    private GuardiaServicio guardiaServicio;

    @Before
    public void prepararPrueba() {
        guardiaRepositorio = new GuardiaRepositorioFalso();
        guardiaServicio = new GuardiaServicio(guardiaRepositorio);
        List<DiaSemana> diasHabiles = Arrays.asList(DiaSemana.LUNES, DiaSemana.MARTES,
                DiaSemana.MIERCOLES, DiaSemana.JUEVES, DiaSemana.VIERNES);
        for (DiaSemana dia : diasHabiles) {
            guardiaRepositorio.agregarClase(dia, LocalTime.of(9, 0), LocalTime.of(13, 0));
        }
    }

    private Guardia crearGuardia(String nombre, String descripcion, BloqueHorario horario) {
        return new Guardia(0, nombre, descripcion, horario.obtenerDias(),
                horario.obtenerHoraInicio(), horario.obtenerHoraFin(), false);
    }

    private Guardia crearGuardiaDeEjemplo() {
        return crearGuardia(NOMBRE, DESCRIPCION,
                new BloqueHorario(DIAS, INICIO, FIN));
    }

    private Guardia registrarGuardiaDeEjemplo() throws SQLException {
        Guardia guardia = crearGuardiaDeEjemplo();
        guardiaServicio.registrarGuardia(guardia);
        return guardia;
    }

    private Guardia copiarGuardia(Guardia guardia) {
        return new Guardia(guardia.obtenerIdGuardia(), guardia.obtenerNombre(),
                guardia.obtenerDescripcion(), guardia.obtenerDias(),
                guardia.obtenerHoraInicio(), guardia.obtenerHoraFin(),
                guardia.obtenerEstaActiva());
    }

    @Test
    public void obtenerBloquesDeClasesJuntaLosDiasConElMismoHorario() throws SQLException {
        guardiaRepositorio.agregarClase(DiaSemana.SABADO, LocalTime.of(8, 0),
                LocalTime.of(10, 0));

        List<BloqueHorario> bloques = guardiaServicio.obtenerBloquesDeClases();

        assertEquals(2, bloques.size());
        assertEquals("Lun, Mar, Mié, Jue, Vie 09:00-13:00", bloques.get(0).toString());
        assertEquals("Sáb 08:00-10:00", bloques.get(1).toString());
    }

    @Test
    public void registrarGuardiaConUnBloqueDeClasesLaGuarda() throws SQLException {
        BloqueHorario bloque = guardiaServicio.obtenerBloquesDeClases().get(0);
        Guardia guardia = crearGuardia(NOMBRE, DESCRIPCION, bloque);

        assertEquals(ResultadoRegistroGuardia.REGISTRADA,
                guardiaServicio.registrarGuardia(guardia));
        assertTrue(bloque.verificarSiCoincideCon(guardia));
    }

    @Test
    public void registrarGuardiaCompletaLaGuardaActiva() throws SQLException {
        Guardia guardia = crearGuardiaDeEjemplo();

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.REGISTRADA, resultado);
        assertEquals(1, guardiaServicio.obtenerGuardiasActivas().size());
        assertTrue(guardiaRepositorio.obtenerGuardiaAlmacenada(
                guardia.obtenerIdGuardia()).obtenerEstaActiva());
    }

    @Test
    public void registrarGuardiaSinDatosRegresaCamposIncompletos() throws SQLException {
        Guardia guardia = crearGuardia(" ", "",
                new BloqueHorario(Collections.<DiaSemana>emptyList(), null, null));

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.CAMPOS_INCOMPLETOS, resultado);
        assertEquals(0, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void obtenerCamposIncompletosIndicaCadaCampoVacio() {
        Guardia guardia = crearGuardia("", DESCRIPCION,
                new BloqueHorario(DIAS, INICIO, null));

        List<CampoGuardia> camposIncompletos = guardiaServicio.obtenerCamposIncompletos(guardia);

        assertEquals(2, camposIncompletos.size());
        assertTrue(camposIncompletos.contains(CampoGuardia.NOMBRE));
        assertTrue(camposIncompletos.contains(CampoGuardia.HORARIO));
    }

    @Test
    public void guardiaSinDiasTieneElHorarioIncompleto() {
        Guardia guardia = crearGuardia(NOMBRE, DESCRIPCION,
                new BloqueHorario(Collections.<DiaSemana>emptyList(), INICIO, FIN));

        List<CampoGuardia> camposIncompletos = guardiaServicio.obtenerCamposIncompletos(guardia);

        assertEquals(Collections.singletonList(CampoGuardia.HORARIO), camposIncompletos);
    }

    @Test
    public void registrarGuardiaConFinAntesDelInicioRegresaHorarioInvalido()
            throws SQLException {
        Guardia guardia = crearGuardia(NOMBRE, DESCRIPCION,
                new BloqueHorario(DIAS, FIN, INICIO));

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.HORARIO_INVALIDO, resultado);
        assertEquals(0, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void registrarGuardiaFueraDelHorarioDeClasesRegresaSinClases()
            throws SQLException {
        Guardia guardia = crearGuardia(NOMBRE, DESCRIPCION,
                new BloqueHorario(DIAS, LocalTime.of(12, 0), LocalTime.of(15, 0)));

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.HORARIO_SIN_CLASES, resultado);
        assertEquals(0, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void registrarGuardiaEnDiaSinClasesRegresaSinClases() throws SQLException {
        Guardia guardia = crearGuardia(NOMBRE, DESCRIPCION,
                new BloqueHorario(Arrays.asList(DiaSemana.VIERNES, DiaSemana.SABADO), INICIO, FIN));

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.HORARIO_SIN_CLASES, resultado);
    }

    @Test
    public void obtenerDiasSinClasesIndicaSoloLosDiasSinClases() throws SQLException {
        Guardia guardia = crearGuardia(NOMBRE, DESCRIPCION,
                new BloqueHorario(Arrays.asList(DiaSemana.DOMINGO, DiaSemana.LUNES,
                DiaSemana.SABADO), INICIO, FIN));

        List<DiaSemana> diasSinClases = guardiaServicio.obtenerDiasSinClases(guardia);

        assertEquals(Arrays.asList(DiaSemana.SABADO, DiaSemana.DOMINGO), diasSinClases);
    }

    @Test
    public void registrarGuardiaConMismoNombreYHorarioRegresaDuplicada() throws SQLException {
        registrarGuardiaDeEjemplo();
        Guardia duplicada = crearGuardia(" guardia de URGENCIAS ", "Otra descripcion",
                new BloqueHorario(Arrays.asList(DiaSemana.VIERNES, DiaSemana.LUNES,
                DiaSemana.MIERCOLES), INICIO, FIN));

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(duplicada);

        assertEquals(ResultadoRegistroGuardia.GUARDIA_DUPLICADA, resultado);
        assertEquals(1, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void registrarGuardiaConMismoNombreYOtroHorarioLaGuarda() throws SQLException {
        registrarGuardiaDeEjemplo();
        Guardia guardia = crearGuardia(NOMBRE, DESCRIPCION,
                new BloqueHorario(DIAS, LocalTime.of(9, 0), LocalTime.of(11, 0)));

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.REGISTRADA, resultado);
    }

    @Test
    public void registrarGuardiaIgualAUnaDadaDeBajaLaGuarda() throws SQLException {
        Guardia guardiaAnterior = registrarGuardiaDeEjemplo();
        guardiaServicio.darDeBajaGuardia(guardiaAnterior.obtenerIdGuardia());

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(
                crearGuardiaDeEjemplo());

        assertEquals(ResultadoRegistroGuardia.REGISTRADA, resultado);
    }

    @Test
    public void registrarGuardiaQuitaEspaciosSobrantes() throws SQLException {
        Guardia guardia = crearGuardia(" " + NOMBRE + " ", DESCRIPCION + " ",
                new BloqueHorario(DIAS, INICIO, FIN));

        guardiaServicio.registrarGuardia(guardia);

        Guardia guardiaAlmacenada = guardiaRepositorio.obtenerGuardiaAlmacenada(
                guardia.obtenerIdGuardia());
        assertEquals(NOMBRE, guardiaAlmacenada.obtenerNombre());
        assertEquals(DESCRIPCION, guardiaAlmacenada.obtenerDescripcion());
    }

    @Test
    public void obtenerHorarioMuestraDiasYHorasLegibles() {
        Guardia guardia = crearGuardiaDeEjemplo();

        assertEquals("Lun, Mié, Vie 10:00-12:00", guardia.obtenerHorario());
    }

    @Test(expected = SQLException.class)
    public void registrarGuardiaSinConexionLanzaExcepcion() throws SQLException {
        guardiaRepositorio.establecerDebeFallarLaConexion(true);

        guardiaServicio.registrarGuardia(crearGuardiaDeEjemplo());
    }

    @Test
    public void modificarGuardiaConCambiosLaActualiza() throws SQLException {
        Guardia original = registrarGuardiaDeEjemplo();
        Guardia modificada = copiarGuardia(original);
        modificada.establecerHoraInicio(LocalTime.of(9, 0));
        modificada.establecerHoraFin(LocalTime.of(13, 0));

        ResultadoModificacionGuardia resultado = guardiaServicio.modificarGuardia(original,
                modificada);

        assertEquals(ResultadoModificacionGuardia.MODIFICADA, resultado);
        assertEquals("Lun, Mié, Vie 09:00-13:00",
                guardiaRepositorio.obtenerGuardiaAlmacenada(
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
    public void modificarGuardiaConFinAntesDelInicioRegresaHorarioInvalido()
            throws SQLException {
        Guardia original = registrarGuardiaDeEjemplo();
        Guardia modificada = copiarGuardia(original);
        modificada.establecerHoraFin(LocalTime.of(9, 30));

        ResultadoModificacionGuardia resultado = guardiaServicio.modificarGuardia(original,
                modificada);

        assertEquals(ResultadoModificacionGuardia.HORARIO_INVALIDO, resultado);
        assertEquals(1, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void modificarGuardiaAUnDiaSinClasesRegresaSinClases() throws SQLException {
        Guardia original = registrarGuardiaDeEjemplo();
        Guardia modificada = copiarGuardia(original);
        modificada.establecerDias(Arrays.asList(DiaSemana.LUNES, DiaSemana.DOMINGO));

        ResultadoModificacionGuardia resultado = guardiaServicio.modificarGuardia(original,
                modificada);

        assertEquals(ResultadoModificacionGuardia.HORARIO_SIN_CLASES, resultado);
        assertEquals(1, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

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
    public void darDeBajaGuardiaQueOtraSesionYaDioDeBajaRegresaNoDisponible()
            throws SQLException {
        Guardia guardia = registrarGuardiaDeEjemplo();
        guardiaRepositorio.establecerOtraSesionDaDeBajaPrimero(true);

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
