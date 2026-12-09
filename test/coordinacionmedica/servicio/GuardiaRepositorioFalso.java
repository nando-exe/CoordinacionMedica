package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IGuardiaRepositorio;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.Horario;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author yajseel
 */
public class GuardiaRepositorioFalso implements IGuardiaRepositorio {

    private final List<Guardia> guardiasAlmacenadas = new ArrayList<>();
    private final List<Horario> clasesActivas = new ArrayList<>();
    private int ultimoIdGuardia = 0;
    private boolean debeFallarLaConexion = false;
    private int numeroDeEscrituras = 0;

    /* Sección: control del repositorio falso desde las pruebas */
    public void establecerDebeFallarLaConexion(boolean debeFallarLaConexion) {
        this.debeFallarLaConexion = debeFallarLaConexion;
    }

    public void agregarClase(DiaSemana dia, LocalTime horaEntrada, LocalTime horaSalida) {
        clasesActivas.add(new Horario(0, 0, dia, horaEntrada, horaSalida));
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

    /* Sección: implementación en memoria del repositorio */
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
    public boolean verificarSiHayClasesEnHorario(DiaSemana dia, LocalTime horaInicio,
            LocalTime horaFin) throws SQLException {
        lanzarErrorSiDebeFallar();
        for (Horario clase : clasesActivas) {
            if (clase.obtenerDiaDeLaSemana() == dia &&
                    !clase.obtenerHoraEntrada().isAfter(horaInicio) &&
                    !clase.obtenerHoraSalida().isBefore(horaFin)) {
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
        guardiasAlmacenadas.add(new Guardia(ultimoIdGuardia, guardia.obtenerNombre(),
                guardia.obtenerDescripcion(), guardia.obtenerDias(), guardia.obtenerHoraInicio(),
                guardia.obtenerHoraFin(), guardia.obtenerEstaActiva()));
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
        numeroDeEscrituras++;
    }

    @Override
    public void darDeBajaGuardia(int idGuardia) throws SQLException {
        lanzarErrorSiDebeFallar();
        obtenerGuardiaAlmacenada(idGuardia).establecerEstaActiva(false);
        numeroDeEscrituras++;
    }

    private void lanzarErrorSiDebeFallar() throws SQLException {
        if (debeFallarLaConexion) {
            throw new SQLException("Error de conexion simulado");
        }
    }
}
