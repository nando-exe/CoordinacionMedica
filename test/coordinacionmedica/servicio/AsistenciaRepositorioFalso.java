package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IAsistenciaRepositorio;
import coordinacionmedica.servicio.entidad.Asistencia;
import coordinacionmedica.servicio.entidad.enumeracion.EstadoAsistencia;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author andre
 */
public class AsistenciaRepositorioFalso implements IAsistenciaRepositorio {
    private final List<Asistencia> asistencias = new ArrayList<>();
    // Guardan que metodo se llamo, para revisarlo en las pruebas
    private boolean seRegistroExtemporanea = false;
    private boolean seModificoAExtemporanea = false;

    /* Sección: control del repositorio falso desde las pruebas */
    public void agregarAsistencia(Asistencia asistencia) {
        asistencias.add(asistencia);
    }

    public List<Asistencia> obtenerAsistencias() {
        return asistencias;
    }

    public boolean obtenerSeRegistroExtemporanea() {
        return seRegistroExtemporanea;
    }

    public boolean obtenerSeModificoAExtemporanea() {
        return seModificoAExtemporanea;
    }

    /* Sección: implementación en memoria del repositorio */
    @Override
    public Optional<Asistencia> obtenerAsistencia(int idAsignacion, LocalDate fecha) {
        for (Asistencia asistencia : asistencias) {
            if (asistencia.obtenerIdAsignacion() == idAsignacion &&
                    asistencia.obtenerFecha().equals(fecha)) {
                return Optional.of(asistencia);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Asistencia> obtenerAsistencias(int idAsignacion) {
        return asistencias;
    }

    @Override
    public boolean registrarEntrada(Asistencia asistencia) {
        asistencias.add(asistencia);
        return true;
    }

    @Override
    public boolean registrarSalida(int idAsistencia, LocalTime horaSalida,
            EstadoAsistencia estado) {
        for (Asistencia asistencia : asistencias) {
            if (asistencia.obtenerIdAsistencia() == idAsistencia) {
                asistencia.establecerHoraSalida(horaSalida);
                asistencia.establecerEstado(estado);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean registrarExtemporanea(Asistencia asistencia) {
        seRegistroExtemporanea = true;
        asistencias.add(asistencia);
        return true;
    }

    @Override
    public boolean modificarAExtemporanea(Asistencia asistencia) {
        seModificoAExtemporanea = true;
        return true;
    }
}
