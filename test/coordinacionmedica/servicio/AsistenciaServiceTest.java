package coordinacionmedica.servicio;

import coordinacionmedica.servicio.pojo.Asignacion;
import coordinacionmedica.servicio.pojo.Asistencia;
import coordinacionmedica.servicio.pojo.Horario;
import coordinacionmedica.servicio.pojo.enumeraciones.DiaSemana;
import coordinacionmedica.servicio.pojo.enumeraciones.EstadoAsistencia;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de CU01 Registrar asistencia y CU02 Registrar asistencia extemporanea.
 *
 * @author andre
 */
public class AsistenciaServiceTest {
    private static final int ID_ESTUDIANTE = 1;
    private static final int ID_ASIGNACION = 10;
    private static final int ID_SUPERVISOR = 1;

    private AsistenciaRepositoryFalso asistenciaRepository;
    private AsignacionRepositoryFalso asignacionRepository;
    private AsistenciaService asistenciaService;

    // Se ejecuta antes de cada prueba: cada una empieza con repositorios vacios
    @Before
    public void setUp() {
        asistenciaRepository = new AsistenciaRepositoryFalso();
        asignacionRepository = new AsignacionRepositoryFalso();
        asistenciaService = new AsistenciaService(asistenciaRepository, asignacionRepository);
    }

    // Asignacion con el mismo horario todos los dias, para que las pruebas
    // funcionen sin importar el dia en que se corran
    private Asignacion crearAsignacion(LocalTime horaEntrada, LocalTime horaSalida) {
        List<Horario> horarios = new ArrayList<>();
        for (DiaSemana dia : DiaSemana.values()) {
            Horario horario = new Horario();
            horario.setIdAsignacion(ID_ASIGNACION);
            horario.setDiaDeLaSemana(dia);
            horario.setHoraEntrada(horaEntrada);
            horario.setHoraSalida(horaSalida);
            horarios.add(horario);
        }
        Asignacion asignacion = new Asignacion();
        asignacion.setIdAsignacion(ID_ASIGNACION);
        asignacion.setIdEstudiante(ID_ESTUDIANTE);
        asignacion.setHorarios(horarios);
        return asignacion;
    }

    private Asistencia crearAsistencia(LocalDate fecha, LocalTime horaEntrada, EstadoAsistencia estado) {
        Asistencia asistencia = new Asistencia();
        asistencia.setIdAsistencia(1);
        asistencia.setIdAsignacion(ID_ASIGNACION);
        asistencia.setFecha(fecha);
        asistencia.setHoraEntrada(horaEntrada);
        asistencia.setEstado(estado);
        return asistencia;
    }

    private Horario crearHorario(LocalTime horaEntrada, LocalTime horaSalida) {
        Horario horario = new Horario();
        horario.setHoraEntrada(horaEntrada);
        horario.setHoraSalida(horaSalida);
        return horario;
    }

    // ------------------------- CU01 Registrar asistencia -------------------------

    @Test
    public void entradaExactaEsATiempo() {
        Horario horario = crearHorario(LocalTime.of(9, 0), LocalTime.of(13, 0));
        assertTrue(asistenciaService.esEntradaATiempo(LocalTime.of(9, 0), horario));
    }

    @Test
    public void entradaDentroDeLaToleranciaEsATiempo() {
        Horario horario = crearHorario(LocalTime.of(9, 0), LocalTime.of(13, 0));
        assertTrue(asistenciaService.esEntradaATiempo(LocalTime.of(9, 5), horario));
    }

    @Test
    public void entradaDespuesDeLaToleranciaNoEsATiempo() {
        Horario horario = crearHorario(LocalTime.of(9, 0), LocalTime.of(13, 0));
        assertFalse(asistenciaService.esEntradaATiempo(LocalTime.of(9, 6), horario));
    }

    @Test
    public void noEsHoraDeSalidaAntesDelHorario() {
        Horario horario = crearHorario(LocalTime.of(9, 0), LocalTime.of(13, 0));
        assertFalse(asistenciaService.esHoraDeSalida(LocalTime.of(12, 59), horario));
    }

    @Test
    public void esHoraDeSalidaALaHoraDelHorario() {
        Horario horario = crearHorario(LocalTime.of(9, 0), LocalTime.of(13, 0));
        assertTrue(asistenciaService.esHoraDeSalida(LocalTime.of(13, 0), horario));
    }

    @Test
    public void noRegistraEntradaSinHorarioAsignado() throws SQLException {
        assertFalse(asistenciaService.registrarEntrada(ID_ESTUDIANTE));
    }

    @Test
    public void registraEntradaComoIncompleta() throws SQLException {
        asignacionRepository.setAsignacion(crearAsignacion(LocalTime.MIN, LocalTime.MAX));

        assertTrue(asistenciaService.registrarEntrada(ID_ESTUDIANTE));
        Asistencia registrada = asistenciaRepository.getAsistencias().get(0);
        assertEquals(EstadoAsistencia.INCOMPLETA, registrada.getEstado());
        assertEquals(LocalDate.now(), registrada.getFecha());
    }

    @Test
    public void noRegistraDosEntradasElMismoDia() throws SQLException {
        asignacionRepository.setAsignacion(crearAsignacion(LocalTime.MIN, LocalTime.MAX));

        asistenciaService.registrarEntrada(ID_ESTUDIANTE);
        assertFalse(asistenciaService.registrarEntrada(ID_ESTUDIANTE));
    }

    @Test
    public void noRegistraSalidaSinEntradaPrevia() throws SQLException {
        asignacionRepository.setAsignacion(crearAsignacion(LocalTime.of(0, 0), LocalTime.of(0, 1)));

        assertFalse(asistenciaService.registrarSalida(ID_ESTUDIANTE));
    }

    @Test
    public void noRegistraSalidaAntesDeLaHoraDeSalida() throws SQLException {
        asignacionRepository.setAsignacion(crearAsignacion(LocalTime.MIN, LocalTime.MAX));
        asistenciaRepository.agregarAsistencia(
                crearAsistencia(LocalDate.now(), LocalTime.MIN, EstadoAsistencia.INCOMPLETA));

        assertFalse(asistenciaService.registrarSalida(ID_ESTUDIANTE));
    }

    @Test
    public void salidaConEntradaATiempoQuedaNormal() throws SQLException {
        // Horario de 00:00 a 00:01: la salida ya esta permitida
        asignacionRepository.setAsignacion(crearAsignacion(LocalTime.of(0, 0), LocalTime.of(0, 1)));
        Asistencia asistencia = crearAsistencia(LocalDate.now(), LocalTime.of(0, 0), EstadoAsistencia.INCOMPLETA);
        asistenciaRepository.agregarAsistencia(asistencia);

        assertTrue(asistenciaService.registrarSalida(ID_ESTUDIANTE));
        assertEquals(EstadoAsistencia.NORMAL, asistencia.getEstado());
    }

    @Test
    public void salidaConEntradaTardeQuedaAnomala() throws SQLException {
        asignacionRepository.setAsignacion(crearAsignacion(LocalTime.of(0, 0), LocalTime.of(0, 1)));
        Asistencia asistencia = crearAsistencia(LocalDate.now(), LocalTime.of(0, 30), EstadoAsistencia.INCOMPLETA);
        asistenciaRepository.agregarAsistencia(asistencia);

        assertTrue(asistenciaService.registrarSalida(ID_ESTUDIANTE));
        assertEquals(EstadoAsistencia.ANOMALA, asistencia.getEstado());
    }

    // ------------------ CU02 Registrar asistencia extemporanea -------------------

    @Test
    public void noRegistraExtemporaneaConFechaDeHoy() throws SQLException {
        asignacionRepository.setAsignacion(crearAsignacion(LocalTime.of(9, 0), LocalTime.of(13, 0)));

        assertFalse(asistenciaService.registrarExtemporanea(ID_ESTUDIANTE, LocalDate.now(),
                LocalTime.of(9, 0), LocalTime.of(13, 0), ID_SUPERVISOR));
    }

    @Test
    public void noRegistraExtemporaneaConSalidaAntesDeLaEntrada() throws SQLException {
        asignacionRepository.setAsignacion(crearAsignacion(LocalTime.of(9, 0), LocalTime.of(13, 0)));

        assertFalse(asistenciaService.registrarExtemporanea(ID_ESTUDIANTE, LocalDate.now().minusDays(1),
                LocalTime.of(13, 0), LocalTime.of(9, 0), ID_SUPERVISOR));
    }

    @Test
    public void noRegistraExtemporaneaSinHorarioAsignado() throws SQLException {
        assertFalse(asistenciaService.registrarExtemporanea(ID_ESTUDIANTE, LocalDate.now().minusDays(1),
                LocalTime.of(9, 0), LocalTime.of(13, 0), ID_SUPERVISOR));
    }

    @Test
    public void registraExtemporaneaNuevaSiNoHayRegistroEseDia() throws SQLException {
        asignacionRepository.setAsignacion(crearAsignacion(LocalTime.of(9, 0), LocalTime.of(13, 0)));

        assertTrue(asistenciaService.registrarExtemporanea(ID_ESTUDIANTE, LocalDate.now().minusDays(1),
                LocalTime.of(9, 0), LocalTime.of(13, 0), ID_SUPERVISOR));
        assertTrue(asistenciaRepository.isSeRegistroExtemporanea());
        assertEquals(EstadoAsistencia.EXTEMPORANEA, asistenciaRepository.getAsistencias().get(0).getEstado());
    }

    @Test
    public void corrigeUnaAsistenciaIncompleta() throws SQLException {
        LocalDate ayer = LocalDate.now().minusDays(1);
        asignacionRepository.setAsignacion(crearAsignacion(LocalTime.of(9, 0), LocalTime.of(13, 0)));
        asistenciaRepository.agregarAsistencia(
                crearAsistencia(ayer, LocalTime.of(9, 10), EstadoAsistencia.INCOMPLETA));

        assertTrue(asistenciaService.registrarExtemporanea(ID_ESTUDIANTE, ayer,
                LocalTime.of(9, 0), LocalTime.of(13, 0), ID_SUPERVISOR));
        assertTrue(asistenciaRepository.isSeModificoAExtemporanea());
    }

    @Test
    public void noRegistraExtemporaneaSiYaHayUnaNormal() throws SQLException {
        LocalDate ayer = LocalDate.now().minusDays(1);
        asignacionRepository.setAsignacion(crearAsignacion(LocalTime.of(9, 0), LocalTime.of(13, 0)));
        asistenciaRepository.agregarAsistencia(
                crearAsistencia(ayer, LocalTime.of(9, 0), EstadoAsistencia.NORMAL));

        assertFalse(asistenciaService.registrarExtemporanea(ID_ESTUDIANTE, ayer,
                LocalTime.of(9, 0), LocalTime.of(13, 0), ID_SUPERVISOR));
    }

    @Test
    public void soloIncompletaYAnomalaSonModificables() {
        Asistencia asistencia = new Asistencia();
        asistencia.setEstado(EstadoAsistencia.INCOMPLETA);
        assertTrue(asistenciaService.esModificable(asistencia));
        asistencia.setEstado(EstadoAsistencia.ANOMALA);
        assertTrue(asistenciaService.esModificable(asistencia));
        asistencia.setEstado(EstadoAsistencia.NORMAL);
        assertFalse(asistenciaService.esModificable(asistencia));
        asistencia.setEstado(EstadoAsistencia.EXTEMPORANEA);
        assertFalse(asistenciaService.esModificable(asistencia));
    }
}
