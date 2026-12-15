package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IGuardiaRepositorio;
import coordinacionmedica.servicio.entidad.EstudianteDeGuardia;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.Horario;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author yajseel
 */
public class GuardiaRepositorioFalso implements IGuardiaRepositorio {

    private final List<Guardia> guardiasAlmacenadas = new ArrayList<>();
    private final Map<EstudianteDeGuardia, List<Horario>> horariosPorEstudiante =
            new LinkedHashMap<>();
    private int ultimoIdGuardia = 0;
    private boolean debeFallarLaConexion = false;
    private boolean otraSesionDaDeBajaPrimero = false;
    private int numeroDeEscrituras = 0;

    public void establecerDebeFallarLaConexion(boolean debeFallarLaConexion) {
        this.debeFallarLaConexion = debeFallarLaConexion;
    }

    public void establecerOtraSesionDaDeBajaPrimero(boolean otraSesionDaDeBajaPrimero) {
        this.otraSesionDaDeBajaPrimero = otraSesionDaDeBajaPrimero;
    }

    public void agregarHorario(EstudianteDeGuardia estudiante, DiaSemana dia,
            LocalTime horaEntrada, LocalTime horaSalida) {
        horariosPorEstudiante.computeIfAbsent(estudiante, clave -> new ArrayList<>())
                .add(new Horario(0, 0, dia, horaEntrada, horaSalida));
    }

    public int obtenerNumeroDeEscrituras() {
        return numeroDeEscrituras;
    }

    public Guardia obtenerGuardiaAlmacenada(int idGuardia) {
        for (Guardia guardiaAlmacenada : guardiasAlmacenadas) {
            if (guardiaAlmacenada.obtenerIdGuardia() == idGuardia) {
                return guardiaAlmacenada;
            }
        }
        return null;
    }

    @Override
    public boolean verificarSiExisteGuardiaActiva(String nombre, List<DiaSemana> dias,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException {
        lanzarErrorSiDebeFallar();
        for (Guardia guardiaAlmacenada : guardiasAlmacenadas) {
            if (guardiaAlmacenada.obtenerEstaActiva() &&
                    guardiaAlmacenada.obtenerNombre().equalsIgnoreCase(nombre) &&
                    guardiaAlmacenada.obtenerDias().equals(dias) &&
                    guardiaAlmacenada.obtenerHoraInicio().equals(horaInicio) &&
                    guardiaAlmacenada.obtenerHoraFin().equals(horaFin)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean verificarSiGuardiaEstaActiva(int idGuardia) throws SQLException {
        lanzarErrorSiDebeFallar();
        Guardia guardiaAlmacenada = obtenerGuardiaAlmacenada(idGuardia);
        return guardiaAlmacenada != null && guardiaAlmacenada.obtenerEstaActiva();
    }

    @Override
    public List<EstudianteDeGuardia> obtenerEstudiantesDisponibles(List<DiaSemana> dias,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException {
        lanzarErrorSiDebeFallar();
        List<EstudianteDeGuardia> disponibles = new ArrayList<>();
        for (EstudianteDeGuardia estudiante : horariosPorEstudiante.keySet()) {
            boolean cubreTodosLosDias = true;
            for (DiaSemana dia : dias) {
                cubreTodosLosDias = cubreTodosLosDias && verificarSiEstudianteCubreHorario(
                        estudiante.obtenerIdEstudiante(), dia, horaInicio, horaFin);
            }
            if (cubreTodosLosDias) {
                disponibles.add(estudiante);
            }
        }
        return disponibles;
    }

    @Override
    public boolean verificarSiEstudianteCubreHorario(int idEstudiante, DiaSemana dia,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException {
        lanzarErrorSiDebeFallar();
        for (Map.Entry<EstudianteDeGuardia, List<Horario>> entrada :
                horariosPorEstudiante.entrySet()) {
            if (entrada.getKey().obtenerIdEstudiante() != idEstudiante) {
                continue;
            }
            for (Horario horario : entrada.getValue()) {
                if (horario.obtenerDiaDeLaSemana() == dia &&
                        !horario.obtenerHoraEntrada().isAfter(horaInicio) &&
                        !horario.obtenerHoraSalida().isBefore(horaFin)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public List<Guardia> obtenerGuardiasActivas() throws SQLException {
        lanzarErrorSiDebeFallar();
        List<Guardia> guardiasActivas = new ArrayList<>();
        for (Guardia guardiaAlmacenada : guardiasAlmacenadas) {
            if (guardiaAlmacenada.obtenerEstaActiva()) {
                guardiasActivas.add(guardiaAlmacenada);
            }
        }
        return guardiasActivas;
    }

    @Override
    public void guardarGuardia(Guardia guardia) throws SQLException {
        lanzarErrorSiDebeFallar();
        ultimoIdGuardia++;
        guardia.establecerIdGuardia(ultimoIdGuardia);
        Guardia guardiaAlmacenada = new Guardia(ultimoIdGuardia, guardia.obtenerNombre(),
                guardia.obtenerDescripcion(), guardia.obtenerDias(), guardia.obtenerHoraInicio(),
                guardia.obtenerHoraFin(), guardia.obtenerEstaActiva());
        guardiaAlmacenada.establecerEstudiante(guardia.obtenerEstudiante());
        guardiasAlmacenadas.add(guardiaAlmacenada);
        numeroDeEscrituras++;
    }

    @Override
    public void actualizarGuardia(Guardia guardia) throws SQLException {
        lanzarErrorSiDebeFallar();
        Guardia guardiaAlmacenada = obtenerGuardiaAlmacenada(guardia.obtenerIdGuardia());
        guardiaAlmacenada.establecerNombre(guardia.obtenerNombre());
        guardiaAlmacenada.establecerDescripcion(guardia.obtenerDescripcion());
        guardiaAlmacenada.establecerDias(guardia.obtenerDias());
        guardiaAlmacenada.establecerHoraInicio(guardia.obtenerHoraInicio());
        guardiaAlmacenada.establecerHoraFin(guardia.obtenerHoraFin());
        guardiaAlmacenada.establecerEstudiante(guardia.obtenerEstudiante());
        numeroDeEscrituras++;
    }

    @Override
    public boolean darDeBajaGuardia(int idGuardia) throws SQLException {
        lanzarErrorSiDebeFallar();
        Guardia guardiaAlmacenada = obtenerGuardiaAlmacenada(idGuardia);
        if (guardiaAlmacenada != null && otraSesionDaDeBajaPrimero) {
            guardiaAlmacenada.establecerEstaActiva(false);
        }
        if (guardiaAlmacenada == null || !guardiaAlmacenada.obtenerEstaActiva()) {
            return false;
        }
        guardiaAlmacenada.establecerEstaActiva(false);
        numeroDeEscrituras++;
        return true;
    }

    private void lanzarErrorSiDebeFallar() throws SQLException {
        if (debeFallarLaConexion) {
            throw new SQLException("Error de conexion simulado");
        }
    }
}
