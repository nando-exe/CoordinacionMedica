package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.EstudianteDeGuardia;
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
    private static final EstudianteDeGuardia LUIS =
            new EstudianteDeGuardia(1, "S24000001", "Luis Ramirez Torres");
    private static final EstudianteDeGuardia MARIA =
            new EstudianteDeGuardia(2, "S23000008", "Maria Torres Diaz");

    private GuardiaRepositorioFalso guardiaRepositorio;
    private GuardiaServicio guardiaServicio;

    @Before
    public void prepararPrueba() {
        guardiaRepositorio = new GuardiaRepositorioFalso();
        guardiaServicio = new GuardiaServicio(guardiaRepositorio);
        List<DiaSemana> diasHabiles = Arrays.asList(DiaSemana.LUNES, DiaSemana.MARTES,
                DiaSemana.MIERCOLES, DiaSemana.JUEVES, DiaSemana.VIERNES);
        for (DiaSemana dia : diasHabiles) {
            guardiaRepositorio.agregarHorario(LUIS, dia, LocalTime.of(9, 0),
                    LocalTime.of(13, 0));
        }
        for (DiaSemana dia : DIAS) {
            guardiaRepositorio.agregarHorario(MARIA, dia, LocalTime.of(14, 0),
                    LocalTime.of(18, 0));
        }
    }

    private Guardia crearGuardiaDeEjemplo() {
        Guardia guardia = new Guardia(0, NOMBRE, DESCRIPCION, DIAS, INICIO, FIN, false);
        guardia.establecerEstudiante(LUIS);
        return guardia;
    }

    private Guardia registrarGuardiaDeEjemplo() throws SQLException {
        Guardia guardia = crearGuardiaDeEjemplo();
        guardiaServicio.registrarGuardia(guardia);
        return guardia;
    }

    private Guardia copiarGuardia(Guardia guardia) {
        Guardia copia = new Guardia(guardia.obtenerIdGuardia(), guardia.obtenerNombre(),
                guardia.obtenerDescripcion(), guardia.obtenerDias(),
                guardia.obtenerHoraInicio(), guardia.obtenerHoraFin(),
                guardia.obtenerEstaActiva());
        copia.establecerEstudiante(guardia.obtenerEstudiante());
        return copia;
    }

    @Test
    public void obtenerEstudiantesDisponiblesRegresaSoloQuienCubreLaGuardia()
            throws SQLException {
        List<EstudianteDeGuardia> disponibles = guardiaServicio.obtenerEstudiantesDisponibles(
                DIAS, INICIO, FIN);

        assertEquals(Collections.singletonList(LUIS), disponibles);
    }

    @Test
    public void obtenerEstudiantesDisponiblesExigeTodosLosDias() throws SQLException {
        List<EstudianteDeGuardia> disponibles = guardiaServicio.obtenerEstudiantesDisponibles(
                Arrays.asList(DiaSemana.LUNES, DiaSemana.MARTES), LocalTime.of(14, 0),
                LocalTime.of(16, 0));

        assertTrue(disponibles.isEmpty());
    }

    @Test
    public void obtenerEstudiantesDisponiblesSinHorarioCompletoRegresaVacio()
            throws SQLException {
        assertTrue(guardiaServicio.obtenerEstudiantesDisponibles(
                Collections.<DiaSemana>emptyList(), INICIO, FIN).isEmpty());
        assertTrue(guardiaServicio.obtenerEstudiantesDisponibles(DIAS, INICIO,
                null).isEmpty());
        assertTrue(guardiaServicio.obtenerEstudiantesDisponibles(DIAS, FIN,
                INICIO).isEmpty());
    }

    @Test
    public void registrarGuardiaCompletaLaGuardaActivaConSuEstudiante() throws SQLException {
        Guardia guardia = crearGuardiaDeEjemplo();

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.REGISTRADA, resultado);
        Guardia guardiaAlmacenada = guardiaRepositorio.obtenerGuardiaAlmacenada(
                guardia.obtenerIdGuardia());
        assertTrue(guardiaAlmacenada.obtenerEstaActiva());
        assertEquals(LUIS, guardiaAlmacenada.obtenerEstudiante());
    }

    @Test
    public void registrarGuardiaSinDatosRegresaCamposIncompletos() throws SQLException {
        Guardia guardia = new Guardia(0, " ", "", Collections.<DiaSemana>emptyList(), null,
                null, false);

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.CAMPOS_INCOMPLETOS, resultado);
        assertEquals(0, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void obtenerCamposIncompletosIndicaCadaCampoVacio() {
        Guardia guardia = crearGuardiaDeEjemplo();
        guardia.establecerNombre("");
        guardia.establecerHoraFin(null);
        guardia.establecerEstudiante(null);

        List<CampoGuardia> camposIncompletos = guardiaServicio.obtenerCamposIncompletos(guardia);

        assertEquals(Arrays.asList(CampoGuardia.NOMBRE, CampoGuardia.HORARIO,
                CampoGuardia.ESTUDIANTE), camposIncompletos);
    }

    @Test
    public void guardiaSinDiasTieneElHorarioIncompleto() {
        Guardia guardia = crearGuardiaDeEjemplo();
        guardia.establecerDias(Collections.<DiaSemana>emptyList());

        List<CampoGuardia> camposIncompletos = guardiaServicio.obtenerCamposIncompletos(guardia);

        assertEquals(Collections.singletonList(CampoGuardia.HORARIO), camposIncompletos);
    }

    @Test
    public void registrarGuardiaConFinAntesDelInicioRegresaHorarioInvalido()
            throws SQLException {
        Guardia guardia = crearGuardiaDeEjemplo();
        guardia.establecerHoraInicio(FIN);
        guardia.establecerHoraFin(INICIO);

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.HORARIO_INVALIDO, resultado);
        assertEquals(0, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void registrarGuardiaFueraDelHorarioDelEstudianteRegresaFueraDeHorario()
            throws SQLException {
        Guardia guardia = crearGuardiaDeEjemplo();
        guardia.establecerHoraInicio(LocalTime.of(12, 0));
        guardia.establecerHoraFin(LocalTime.of(15, 0));

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.ESTUDIANTE_FUERA_DE_HORARIO, resultado);
        assertEquals(0, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void registrarGuardiaConEstudianteDeOtroHorarioRegresaFueraDeHorario()
            throws SQLException {
        Guardia guardia = crearGuardiaDeEjemplo();
        guardia.establecerEstudiante(MARIA);

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.ESTUDIANTE_FUERA_DE_HORARIO, resultado);
    }

    @Test
    public void obtenerDiasFueraDelHorarioIndicaSoloLosDiasQueNoCubre() throws SQLException {
        Guardia guardia = crearGuardiaDeEjemplo();
        guardia.establecerDias(Arrays.asList(DiaSemana.DOMINGO, DiaSemana.LUNES,
                DiaSemana.SABADO));

        List<DiaSemana> diasFueraDeHorario =
                guardiaServicio.obtenerDiasFueraDelHorarioDelEstudiante(guardia);

        assertEquals(Arrays.asList(DiaSemana.SABADO, DiaSemana.DOMINGO), diasFueraDeHorario);
    }

    @Test
    public void registrarGuardiaConMismoNombreYHorarioRegresaDuplicada() throws SQLException {
        registrarGuardiaDeEjemplo();
        Guardia duplicada = crearGuardiaDeEjemplo();
        duplicada.establecerNombre(" guardia de URGENCIAS ");
        duplicada.establecerDescripcion("Otra descripcion");
        duplicada.establecerDias(Arrays.asList(DiaSemana.VIERNES, DiaSemana.LUNES,
                DiaSemana.MIERCOLES));

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(duplicada);

        assertEquals(ResultadoRegistroGuardia.GUARDIA_DUPLICADA, resultado);
        assertEquals(1, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void registrarGuardiaConMismoNombreYOtroHorarioLaGuarda() throws SQLException {
        registrarGuardiaDeEjemplo();
        Guardia guardia = crearGuardiaDeEjemplo();
        guardia.establecerHoraInicio(LocalTime.of(9, 0));
        guardia.establecerHoraFin(LocalTime.of(11, 0));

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
        Guardia guardia = crearGuardiaDeEjemplo();
        guardia.establecerNombre(" " + NOMBRE + " ");
        guardia.establecerDescripcion(DESCRIPCION + " ");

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

    @Test
    public void estudianteDeGuardiaSeMuestraConSuMatricula() {
        assertEquals("Luis Ramirez Torres (S24000001)", LUIS.toString());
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
    public void modificarGuardiaCambiandoSoloElEstudianteLaActualiza() throws SQLException {
        Guardia original = registrarGuardiaDeEjemplo();
        Guardia modificada = copiarGuardia(original);
        modificada.establecerHoraInicio(LocalTime.of(14, 0));
        modificada.establecerHoraFin(LocalTime.of(16, 0));
        modificada.establecerEstudiante(MARIA);

        ResultadoModificacionGuardia resultado = guardiaServicio.modificarGuardia(original,
                modificada);

        assertEquals(ResultadoModificacionGuardia.MODIFICADA, resultado);
        assertEquals(MARIA, guardiaRepositorio.obtenerGuardiaAlmacenada(
                original.obtenerIdGuardia()).obtenerEstudiante());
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
    public void modificarGuardiaSinEstudianteRegresaCamposIncompletos() throws SQLException {
        Guardia original = registrarGuardiaDeEjemplo();
        Guardia modificada = copiarGuardia(original);
        modificada.establecerEstudiante(null);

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
    public void modificarGuardiaAUnDiaQueElEstudianteNoCubreRegresaFueraDeHorario()
            throws SQLException {
        Guardia original = registrarGuardiaDeEjemplo();
        Guardia modificada = copiarGuardia(original);
        modificada.establecerDias(Arrays.asList(DiaSemana.LUNES, DiaSemana.DOMINGO));

        ResultadoModificacionGuardia resultado = guardiaServicio.modificarGuardia(original,
                modificada);

        assertEquals(ResultadoModificacionGuardia.ESTUDIANTE_FUERA_DE_HORARIO, resultado);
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
