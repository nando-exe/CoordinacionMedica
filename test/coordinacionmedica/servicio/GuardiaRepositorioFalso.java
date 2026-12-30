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
    public boolean verificarSiExisteOtraGuardiaIgual(Guardia guardia) throws SQLException {
        lanzarErrorSiDebeFallar();
        for (Guardia guardiaAlmacenada : guardiasAlmacenadas) {
            if (guardiaAlmacenada.obtenerEstaActiva() &&
                    guardiaAlmacenada.obtenerIdGuardia() != guardia.obtenerIdGuardia() &&
                    guardiaAlmacenada.obtenerNombre().equalsIgnoreCase(guardia.obtenerNombre()) &&
                    guardiaAlmacenada.obtenerDias().equals(guardia.obtenerDias()) &&
                    guardiaAlmacenada.obtenerHoraInicio().equals(guardia.obtenerHoraInicio()) &&
                    guardiaAlmacenada.obtenerHoraFin().equals(guardia.obtenerHoraFin())) {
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
    public Map<EstudianteDeGuardia, List<Horario>> obtenerHorariosDeEstudiantes()
            throws SQLException {
        lanzarErrorSiDebeFallar();
        Map<EstudianteDeGuardia, List<Horario>> copia = new LinkedHashMap<>();
        for (Map.Entry<EstudianteDeGuardia, List<Horario>> entrada :
                horariosPorEstudiante.entrySet()) {
            copia.put(entrada.getKey(), new ArrayList<>(entrada.getValue()));
        }
        return copia;
    }

    @Override
    public List<Horario> obtenerHorarioDeClases(int idEstudiante) throws SQLException {
        lanzarErrorSiDebeFallar();
        for (Map.Entry<EstudianteDeGuardia, List<Horario>> entrada :
                horariosPorEstudiante.entrySet()) {
            if (entrada.getKey().obtenerIdEstudiante() == idEstudiante) {
                return new ArrayList<>(entrada.getValue());
            }
        }
        return new ArrayList<>();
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
