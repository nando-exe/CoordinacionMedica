package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.Asignacion;
import coordinacionmedica.servicio.entidad.Asistencia;
import coordinacionmedica.servicio.entidad.Horario;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import coordinacionmedica.servicio.entidad.enumeracion.EstadoAsistencia;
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
 * @author andre
 */
public class AsistenciaServicioTest {
    private static final int ID_ESTUDIANTE = 1;
    private static final int ID_ASIGNACION = 10;
    private static final int ID_SUPERVISOR = 1;

    private AsistenciaRepositorioFalso asistenciaRepositorio;
    private AsignacionRepositorioFalso asignacionRepositorio;
    private AsistenciaServicio asistenciaServicio;

    /* Sección: preparación de cada prueba */
    // Cada prueba empieza con repositorios vacios
    @Before
    public void prepararPrueba() {
        asistenciaRepositorio = new AsistenciaRepositorioFalso();
        asignacionRepositorio = new AsignacionRepositorioFalso();
        asistenciaServicio = new AsistenciaServicio(asistenciaRepositorio, asignacionRepositorio);
    }

    /* Sección: datos de ejemplo para las pruebas */
    // Asignacion con el mismo horario todos los dias, para que las pruebas
    // funcionen sin importar el dia en que se corran
    private Asignacion crearAsignacion(LocalTime horaEntrada, LocalTime horaSalida) {
        List<Horario> horarios = new ArrayList<>();
        for (DiaSemana dia : DiaSemana.values()) {
            Horario horario = new Horario();
            horario.establecerIdAsignacion(ID_ASIGNACION);
            horario.establecerDiaDeLaSemana(dia);
            horario.establecerHoraEntrada(horaEntrada);
            horario.establecerHoraSalida(horaSalida);
            horarios.add(horario);
        }
        Asignacion asignacion = new Asignacion();
        asignacion.establecerIdAsignacion(ID_ASIGNACION);
        asignacion.establecerIdEstudiante(ID_ESTUDIANTE);
        asignacion.establecerHorarios(horarios);
        return asignacion;
    }

    private Asistencia crearAsistencia(LocalDate fecha, LocalTime horaEntrada,
            EstadoAsistencia estado) {
        Asistencia asistencia = new Asistencia();
        asistencia.establecerIdAsistencia(1);
        asistencia.establecerIdAsignacion(ID_ASIGNACION);
        asistencia.establecerFecha(fecha);
        asistencia.establecerHoraEntrada(horaEntrada);
        asistencia.establecerEstado(estado);
        return asistencia;
    }

    private boolean registrarExtemporanea(LocalDate fecha, LocalTime horaEntrada,
            LocalTime horaSalida) throws SQLException {
        Asistencia datos = new Asistencia();
        datos.establecerFecha(fecha);
        datos.establecerHoraEntrada(horaEntrada);
        datos.establecerHoraSalida(horaSalida);
        datos.establecerIdSupervisor(ID_SUPERVISOR);
        return asistenciaServicio.registrarExtemporanea(ID_ESTUDIANTE, datos);
    }

    private Horario crearHorario(LocalTime horaEntrada, LocalTime horaSalida) {
        Horario horario = new Horario();
        horario.establecerHoraEntrada(horaEntrada);
        horario.establecerHoraSalida(horaSalida);
        return horario;
    }

    /* Sección: CU01 Registrar asistencia */

    @Test
    public void entradaExactaEsATiempo() {
        Horario horario = crearHorario(LocalTime.of(9, 0), LocalTime.of(13, 0));
        assertTrue(asistenciaServicio.verificarSiEntradaEsATiempo(LocalTime.of(9, 0), horario));
    }

    @Test
    public void entradaDentroDeLaToleranciaEsATiempo() {
        Horario horario = crearHorario(LocalTime.of(9, 0), LocalTime.of(13, 0));
        assertTrue(asistenciaServicio.verificarSiEntradaEsATiempo(LocalTime.of(9, 5), horario));
    }

    @Test
    public void entradaDespuesDeLaToleranciaNoEsATiempo() {
        Horario horario = crearHorario(LocalTime.of(9, 0), LocalTime.of(13, 0));
        assertFalse(asistenciaServicio.verificarSiEntradaEsATiempo(LocalTime.of(9, 6), horario));
    }

    @Test
    public void noEsHoraDeSalidaAntesDelHorario() {
        Horario horario = crearHorario(LocalTime.of(9, 0), LocalTime.of(13, 0));
        assertFalse(asistenciaServicio.verificarSiEsHoraDeSalida(LocalTime.of(12, 59), horario));
    }

    @Test
    public void esHoraDeSalidaALaHoraDelHorario() {
        Horario horario = crearHorario(LocalTime.of(9, 0), LocalTime.of(13, 0));
        assertTrue(asistenciaServicio.verificarSiEsHoraDeSalida(LocalTime.of(13, 0), horario));
    }

    @Test
    public void noRegistraEntradaSinHorarioAsignado() throws SQLException {
        assertFalse(asistenciaServicio.registrarEntrada(ID_ESTUDIANTE));
    }

    @Test
    public void registraEntradaComoIncompleta() throws SQLException {
        asignacionRepositorio.establecerAsignacion(crearAsignacion(LocalTime.MIN, LocalTime.MAX));

        assertTrue(asistenciaServicio.registrarEntrada(ID_ESTUDIANTE));
        Asistencia registrada = asistenciaRepositorio.obtenerAsistencias().get(0);
        assertEquals(EstadoAsistencia.INCOMPLETA, registrada.obtenerEstado());
        assertEquals(LocalDate.now(), registrada.obtenerFecha());
    }

    @Test
    public void noRegistraDosEntradasElMismoDia() throws SQLException {
        asignacionRepositorio.establecerAsignacion(crearAsignacion(LocalTime.MIN, LocalTime.MAX));

        asistenciaServicio.registrarEntrada(ID_ESTUDIANTE);
        assertFalse(asistenciaServicio.registrarEntrada(ID_ESTUDIANTE));
    }

    @Test
    public void noRegistraSalidaSinEntradaPrevia() throws SQLException {
        asignacionRepositorio.establecerAsignacion(crearAsignacion(LocalTime.of(0, 0),
                LocalTime.of(0, 1)));

        assertFalse(asistenciaServicio.registrarSalida(ID_ESTUDIANTE));
    }

    @Test
    public void noRegistraSalidaAntesDeLaHoraDeSalida() throws SQLException {
        asignacionRepositorio.establecerAsignacion(crearAsignacion(LocalTime.MIN, LocalTime.MAX));
        asistenciaRepositorio.agregarAsistencia(
                crearAsistencia(LocalDate.now(), LocalTime.MIN, EstadoAsistencia.INCOMPLETA));

        assertFalse(asistenciaServicio.registrarSalida(ID_ESTUDIANTE));
    }

    @Test
    public void salidaConEntradaATiempoQuedaNormal() throws SQLException {
        // Horario de 00:00 a 00:01: la salida ya esta permitida
        asignacionRepositorio.establecerAsignacion(crearAsignacion(LocalTime.of(0, 0),
                LocalTime.of(0, 1)));
        Asistencia asistencia = crearAsistencia(LocalDate.now(), LocalTime.of(0, 0),
                EstadoAsistencia.INCOMPLETA);
        asistenciaRepositorio.agregarAsistencia(asistencia);

        assertTrue(asistenciaServicio.registrarSalida(ID_ESTUDIANTE));
        assertEquals(EstadoAsistencia.NORMAL, asistencia.obtenerEstado());
    }

    @Test
    public void salidaConEntradaTardeQuedaAnomala() throws SQLException {
        asignacionRepositorio.establecerAsignacion(crearAsignacion(LocalTime.of(0, 0),
                LocalTime.of(0, 1)));
        Asistencia asistencia = crearAsistencia(LocalDate.now(), LocalTime.of(0, 30),
                EstadoAsistencia.INCOMPLETA);
        asistenciaRepositorio.agregarAsistencia(asistencia);

        assertTrue(asistenciaServicio.registrarSalida(ID_ESTUDIANTE));
        assertEquals(EstadoAsistencia.ANOMALA, asistencia.obtenerEstado());
    }

    /* Sección: CU02 Registrar asistencia extemporanea */

    @Test
    public void noRegistraExtemporaneaConFechaDeHoy() throws SQLException {
        asignacionRepositorio.establecerAsignacion(crearAsignacion(LocalTime.of(9, 0),
                LocalTime.of(13, 0)));

        assertFalse(registrarExtemporanea(LocalDate.now(),
                LocalTime.of(9, 0), LocalTime.of(13, 0)));
    }

    @Test
    public void noRegistraExtemporaneaConSalidaAntesDeLaEntrada() throws SQLException {
        asignacionRepositorio.establecerAsignacion(crearAsignacion(LocalTime.of(9, 0),
                LocalTime.of(13, 0)));

        assertFalse(registrarExtemporanea(LocalDate.now().minusDays(1),
                LocalTime.of(13, 0), LocalTime.of(9, 0)));
    }

    @Test
    public void noRegistraExtemporaneaSinHorarioAsignado() throws SQLException {
        assertFalse(registrarExtemporanea(LocalDate.now().minusDays(1),
                LocalTime.of(9, 0), LocalTime.of(13, 0)));
    }

    @Test
    public void registraExtemporaneaNuevaSiNoHayRegistroEseDia() throws SQLException {
        asignacionRepositorio.establecerAsignacion(crearAsignacion(LocalTime.of(9, 0),
                LocalTime.of(13, 0)));

        assertTrue(registrarExtemporanea(LocalDate.now().minusDays(1),
                LocalTime.of(9, 0), LocalTime.of(13, 0)));
        assertTrue(asistenciaRepositorio.obtenerSeRegistroExtemporanea());
        assertEquals(EstadoAsistencia.EXTEMPORANEA,
                asistenciaRepositorio.obtenerAsistencias().get(0).obtenerEstado());
    }

    @Test
    public void corrigeUnaAsistenciaIncompleta() throws SQLException {
        LocalDate ayer = LocalDate.now().minusDays(1);
        asignacionRepositorio.establecerAsignacion(crearAsignacion(LocalTime.of(9, 0),
                LocalTime.of(13, 0)));
        asistenciaRepositorio.agregarAsistencia(
                crearAsistencia(ayer, LocalTime.of(9, 10), EstadoAsistencia.INCOMPLETA));

        assertTrue(registrarExtemporanea(ayer,
                LocalTime.of(9, 0), LocalTime.of(13, 0)));
        assertTrue(asistenciaRepositorio.obtenerSeModificoAExtemporanea());
    }

    @Test
    public void noRegistraExtemporaneaSiYaHayUnaNormal() throws SQLException {
        LocalDate ayer = LocalDate.now().minusDays(1);
        asignacionRepositorio.establecerAsignacion(crearAsignacion(LocalTime.of(9, 0),
                LocalTime.of(13, 0)));
        asistenciaRepositorio.agregarAsistencia(
                crearAsistencia(ayer, LocalTime.of(9, 0), EstadoAsistencia.NORMAL));

        assertFalse(registrarExtemporanea(ayer,
                LocalTime.of(9, 0), LocalTime.of(13, 0)));
    }

    @Test
    public void soloIncompletaYAnomalaSonModificables() {
        Asistencia asistencia = new Asistencia();
        asistencia.establecerEstado(EstadoAsistencia.INCOMPLETA);
        assertTrue(asistenciaServicio.verificarSiEsModificable(asistencia));
        asistencia.establecerEstado(EstadoAsistencia.ANOMALA);
        assertTrue(asistenciaServicio.verificarSiEsModificable(asistencia));
        asistencia.establecerEstado(EstadoAsistencia.NORMAL);
        assertFalse(asistenciaServicio.verificarSiEsModificable(asistencia));
        asistencia.establecerEstado(EstadoAsistencia.EXTEMPORANEA);
        assertFalse(asistenciaServicio.verificarSiEsModificable(asistencia));
    }
}
