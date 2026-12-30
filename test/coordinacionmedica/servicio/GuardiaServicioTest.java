package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.EstudianteDeGuardia;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.Horario;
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
    private static final EstudianteDeGuardia FERNANDO =
            new EstudianteDeGuardia(4, "S24000401", "Fernando Ruiz Castro");
    private static final LocalTime INICIO_NOCHE = LocalTime.of(20, 0);
    private static final LocalTime FIN_NOCHE = LocalTime.of(8, 0);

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
        for (DiaSemana dia : Arrays.asList(DiaSemana.LUNES, DiaSemana.MIERCOLES,
                DiaSemana.VIERNES)) {
            guardiaRepositorio.agregarHorario(FERNANDO, dia, INICIO_NOCHE,
                    LocalTime.of(23, 59));
            guardiaRepositorio.agregarHorario(FERNANDO, Guardia.obtenerDiaSiguiente(dia),
                    LocalTime.MIDNIGHT, FIN_NOCHE);
        }
    }

    private Guardia crearGuardiaNocturna(DiaSemana dia, LocalTime horaInicio,
            LocalTime horaFin) {
        Guardia guardia = new Guardia(0, "Guardia nocturna", DESCRIPCION,
                Collections.singletonList(dia), horaInicio, horaFin, false);
        guardia.establecerEstudiante(FERNANDO);
        return guardia;
    }

    @Test
    public void registrarGuardiaNocturnaEnNocheSinHorarioNoSeGuarda() throws SQLException {
        Guardia guardia = crearGuardiaNocturna(DiaSemana.MARTES, INICIO_NOCHE, FIN_NOCHE);

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.ESTUDIANTE_FUERA_DE_HORARIO, resultado);
    }

    @Test
    public void registrarGuardiaNocturnaCubiertaPorSuHorarioSeGuarda() throws SQLException {
        Guardia guardia = crearGuardiaNocturna(DiaSemana.LUNES, INICIO_NOCHE, FIN_NOCHE);

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.REGISTRADA, resultado);
        assertTrue(guardia.verificarSiTerminaAlDiaSiguiente());
    }

    @Test
    public void registrarGuardiaNocturnaQueTerminaFueraDeSuHorarioNoSeGuarda()
            throws SQLException {
        Guardia guardia = crearGuardiaNocturna(DiaSemana.LUNES, INICIO_NOCHE,
                LocalTime.of(9, 0));

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.ESTUDIANTE_FUERA_DE_HORARIO, resultado);
        assertEquals(Collections.singletonList(DiaSemana.LUNES),
                guardiaServicio.obtenerDiasFueraDelHorarioDelEstudiante(guardia));
    }

    @Test
    public void registrarGuardiaQueTerminaALaMedianocheSeGuarda() throws SQLException {
        Guardia guardia = crearGuardiaNocturna(DiaSemana.MIERCOLES, INICIO_NOCHE,
                LocalTime.MIDNIGHT);

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.REGISTRADA, resultado);
        assertEquals(1, guardia.obtenerTramos().size());
    }

    @Test
    public void registrarGuardiaQueChocaConLaMadrugadaDeOtraNoSeGuarda() throws SQLException {
        guardiaServicio.registrarGuardia(crearGuardiaNocturna(DiaSemana.LUNES, INICIO_NOCHE,
                FIN_NOCHE));
        Guardia guardiaDelMartes = crearGuardiaNocturna(DiaSemana.MARTES, LocalTime.of(7, 0),
                FIN_NOCHE);
        guardiaDelMartes.establecerNombre("Guardia de madrugada");

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardiaDelMartes);

        assertEquals(ResultadoRegistroGuardia.ESTUDIANTE_CON_GUARDIA, resultado);
    }

    @Test
    public void registrarGuardiaNocturnaDelDomingoUsaElHorarioDelLunes() throws SQLException {
        EstudianteDeGuardia gabriela = new EstudianteDeGuardia(5, "S24000402",
                "Gabriela Soto Mendez");
        guardiaRepositorio.agregarHorario(gabriela, DiaSemana.DOMINGO, INICIO_NOCHE,
                LocalTime.of(23, 59));
        guardiaRepositorio.agregarHorario(gabriela, DiaSemana.LUNES, LocalTime.MIDNIGHT,
                FIN_NOCHE);
        Guardia guardia = crearGuardiaNocturna(DiaSemana.DOMINGO, INICIO_NOCHE, FIN_NOCHE);
        guardia.establecerEstudiante(gabriela);

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(guardia);

        assertEquals(ResultadoRegistroGuardia.REGISTRADA, resultado);
        assertEquals(DiaSemana.LUNES, guardia.obtenerTramos().get(1).obtenerDia());
    }

    @Test
    public void obtenerEstudiantesDisponiblesDeNocheSoloRegresaAQuienTieneHorarioNocturno()
            throws SQLException {
        List<EstudianteDeGuardia> disponibles = guardiaServicio.obtenerEstudiantesDisponibles(
                crearGuardiaNocturna(DiaSemana.VIERNES, INICIO_NOCHE, FIN_NOCHE));

        assertEquals(Collections.singletonList(FERNANDO), disponibles);
    }

    @Test
    public void obtenerHorarioDeGuardiaNocturnaIndicaQueTerminaAlDiaSiguiente() {
        Guardia guardia = crearGuardiaNocturna(DiaSemana.LUNES, INICIO_NOCHE, FIN_NOCHE);

        assertEquals("Lun 20:00-08:00 (termina al día siguiente)", guardia.obtenerHorario());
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

    private Guardia crearGuardiaConHorario(List<DiaSemana> dias, LocalTime horaInicio,
            LocalTime horaFin) {
        Guardia guardia = new Guardia(0, NOMBRE, DESCRIPCION, dias, horaInicio, horaFin, false);
        guardia.establecerEstudiante(LUIS);
        return guardia;
    }

    @Test
    public void obtenerEstudiantesDisponiblesRegresaSoloQuienCubreLaGuardia()
            throws SQLException {
        List<EstudianteDeGuardia> disponibles = guardiaServicio.obtenerEstudiantesDisponibles(
                crearGuardiaDeEjemplo());

        assertEquals(Collections.singletonList(LUIS), disponibles);
    }

    @Test
    public void obtenerEstudiantesDisponiblesExigeTodosLosDias() throws SQLException {
        List<EstudianteDeGuardia> disponibles = guardiaServicio.obtenerEstudiantesDisponibles(
                crearGuardiaConHorario(Arrays.asList(DiaSemana.LUNES, DiaSemana.MARTES),
                LocalTime.of(14, 0), LocalTime.of(16, 0)));

        assertTrue(disponibles.isEmpty());
    }

    @Test
    public void obtenerEstudiantesDisponiblesSinHorarioCompletoRegresaATodosLosAsignados()
            throws SQLException {
        List<EstudianteDeGuardia> todos = Arrays.asList(LUIS, MARIA, FERNANDO);

        assertEquals(todos, guardiaServicio.obtenerEstudiantesDisponibles(
                crearGuardiaConHorario(Collections.<DiaSemana>emptyList(), INICIO, FIN)));
        assertEquals(todos, guardiaServicio.obtenerEstudiantesDisponibles(
                crearGuardiaConHorario(DIAS, INICIO, null)));
    }

    @Test
    public void obtenerEstudiantesDisponiblesConRangoInvalidoRegresaVacio()
            throws SQLException {
        assertTrue(guardiaServicio.obtenerEstudiantesDisponibles(crearGuardiaConHorario(
                DIAS, FIN, INICIO)).isEmpty());
    }

    @Test
    public void obtenerHorarioDeClasesRegresaLosBloquesDelEstudiante() throws SQLException {
        List<Horario> horarioDeClases = guardiaServicio.obtenerHorarioDeClases(MARIA);

        assertEquals(3, horarioDeClases.size());
        assertEquals(LocalTime.of(14, 0), horarioDeClases.get(0).obtenerHoraEntrada());
    }

    @Test
    public void obtenerOtrasGuardiasDelEstudianteExcluyeLaGuardiaEnEdicion()
            throws SQLException {
        Guardia guardiaDeUrgencias = registrarGuardiaDeEjemplo();
        Guardia guardiaDelMartes = crearGuardiaConHorario(
                Collections.singletonList(DiaSemana.MARTES), INICIO, FIN);
        guardiaDelMartes.establecerNombre("Guardia de consulta externa");
        guardiaServicio.registrarGuardia(guardiaDelMartes);

        List<Guardia> otrasGuardias = guardiaServicio.obtenerOtrasGuardiasDelEstudiante(
                copiarGuardia(guardiaDelMartes));

        assertEquals(1, otrasGuardias.size());
        assertEquals(guardiaDeUrgencias.obtenerIdGuardia(),
                otrasGuardias.get(0).obtenerIdGuardia());
    }

    @Test
    public void obtenerEstudiantesDisponiblesExcluyeAQuienYaTieneGuardiaEncimada()
            throws SQLException {
        registrarGuardiaDeEjemplo();

        List<EstudianteDeGuardia> disponibles = guardiaServicio.obtenerEstudiantesDisponibles(
                crearGuardiaConHorario(Collections.singletonList(DiaSemana.LUNES),
                LocalTime.of(11, 0), LocalTime.of(13, 0)));

        assertTrue(disponibles.isEmpty());
    }

    @Test
    public void obtenerEstudiantesDisponiblesAlEditarIncluyeAlEstudianteDeLaMismaGuardia()
            throws SQLException {
        Guardia guardia = registrarGuardiaDeEjemplo();

        List<EstudianteDeGuardia> disponibles = guardiaServicio.obtenerEstudiantesDisponibles(
                copiarGuardia(guardia));

        assertEquals(Collections.singletonList(LUIS), disponibles);
    }

    @Test
    public void registrarGuardiaConEstudianteQueYaTieneGuardiaEncimadaNoLaGuarda()
            throws SQLException {
        registrarGuardiaDeEjemplo();
        Guardia otraGuardia = crearGuardiaConHorario(
                Collections.singletonList(DiaSemana.MIERCOLES), LocalTime.of(9, 0),
                LocalTime.of(11, 0));
        otraGuardia.establecerNombre("Guardia de consulta externa");

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(otraGuardia);

        assertEquals(ResultadoRegistroGuardia.ESTUDIANTE_CON_GUARDIA, resultado);
        assertEquals(1, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void modificarGuardiaParaQuedarIgualAOtraRegresaDuplicada() throws SQLException {
        EstudianteDeGuardia ana = new EstudianteDeGuardia(3, "S24000002", "Ana Lopez Garcia");
        for (DiaSemana dia : DiaSemana.values()) {
            guardiaRepositorio.agregarHorario(ana, dia, LocalTime.of(9, 0), LocalTime.of(13, 0));
        }
        registrarGuardiaDeEjemplo();
        Guardia guardiaDelMartes = crearGuardiaConHorario(
                Collections.singletonList(DiaSemana.MARTES), INICIO, FIN);
        guardiaDelMartes.establecerEstudiante(ana);
        guardiaServicio.registrarGuardia(guardiaDelMartes);
        Guardia modificada = copiarGuardia(guardiaDelMartes);
        modificada.establecerDias(DIAS);

        ResultadoModificacionGuardia resultado = guardiaServicio.modificarGuardia(
                guardiaDelMartes, modificada);

        assertEquals(ResultadoModificacionGuardia.GUARDIA_DUPLICADA, resultado);
        assertEquals(2, guardiaRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void modificarSoloLaDescripcionNoLaConsideraDuplicadaDeSiMisma()
            throws SQLException {
        Guardia guardia = registrarGuardiaDeEjemplo();
        Guardia modificada = copiarGuardia(guardia);
        modificada.establecerDescripcion("Cobertura del turno matutino");

        ResultadoModificacionGuardia resultado = guardiaServicio.modificarGuardia(guardia,
                modificada);

        assertEquals(ResultadoModificacionGuardia.MODIFICADA, resultado);
    }

    @Test
    public void registrarGuardiaQueSoloSeTocaEnLaHoraDeCambioSiSeGuarda()
            throws SQLException {
        registrarGuardiaDeEjemplo();
        Guardia otraGuardia = crearGuardiaConHorario(
                Collections.singletonList(DiaSemana.LUNES), LocalTime.of(12, 0),
                LocalTime.of(13, 0));
        otraGuardia.establecerNombre("Guardia de consulta externa");

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(otraGuardia);

        assertEquals(ResultadoRegistroGuardia.REGISTRADA, resultado);
    }

    @Test
    public void registrarGuardiaDelMismoEstudianteEnOtroDiaSiSeGuarda() throws SQLException {
        registrarGuardiaDeEjemplo();
        Guardia otraGuardia = crearGuardiaConHorario(
                Collections.singletonList(DiaSemana.MARTES), INICIO, FIN);
        otraGuardia.establecerNombre("Guardia de consulta externa");

        ResultadoRegistroGuardia resultado = guardiaServicio.registrarGuardia(otraGuardia);

        assertEquals(ResultadoRegistroGuardia.REGISTRADA, resultado);
    }

    @Test
    public void buscarGuardiaQueChocaRegresaLaGuardiaEncimada() throws SQLException {
        Guardia guardiaExistente = registrarGuardiaDeEjemplo();
        Guardia otraGuardia = crearGuardiaConHorario(
                Collections.singletonList(DiaSemana.VIERNES), LocalTime.of(11, 30),
                LocalTime.of(12, 30));

        Guardia guardiaQueChoca = guardiaServicio.buscarGuardiaQueChocaConElEstudiante(
                otraGuardia);

        assertEquals(guardiaExistente.obtenerIdGuardia(), guardiaQueChoca.obtenerIdGuardia());
    }

    @Test
    public void modificarGuardiaParaEncimarlaConOtraDelEstudianteNoLaActualiza()
            throws SQLException {
        registrarGuardiaDeEjemplo();
        Guardia guardiaDelMartes = crearGuardiaConHorario(
                Collections.singletonList(DiaSemana.MARTES), INICIO, FIN);
        guardiaDelMartes.establecerNombre("Guardia de consulta externa");
        guardiaServicio.registrarGuardia(guardiaDelMartes);
        Guardia modificada = copiarGuardia(guardiaDelMartes);
        modificada.establecerDias(Arrays.asList(DiaSemana.MARTES, DiaSemana.MIERCOLES));

        ResultadoModificacionGuardia resultado = guardiaServicio.modificarGuardia(
                guardiaDelMartes, modificada);

        assertEquals(ResultadoModificacionGuardia.ESTUDIANTE_CON_GUARDIA, resultado);
        assertEquals(2, guardiaRepositorio.obtenerNumeroDeEscrituras());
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
    public void registrarGuardiaConInicioIgualAlFinRegresaHorarioInvalido()
            throws SQLException {
        Guardia guardia = crearGuardiaDeEjemplo();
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
        guardia.establecerHoraInicio(LocalTime.of(12, 0));
        guardia.establecerHoraFin(LocalTime.of(13, 0));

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
    public void modificarGuardiaConInicioIgualAlFinRegresaHorarioInvalido()
            throws SQLException {
        Guardia original = registrarGuardiaDeEjemplo();
        Guardia modificada = copiarGuardia(original);
        modificada.establecerHoraFin(INICIO);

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
