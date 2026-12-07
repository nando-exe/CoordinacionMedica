package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IAsistenciaRepository;
import coordinacionmedica.servicio.pojo.Asistencia;
import coordinacionmedica.servicio.pojo.enumeraciones.EstadoAsistencia;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio falso para las pruebas: guarda las asistencias en una lista
 * en memoria en lugar de la base de datos.
 *
 * @author andre
 */
public class AsistenciaRepositoryFalso implements IAsistenciaRepository {
    private final List<Asistencia> asistencias = new ArrayList<>();
    // Guardan que metodo se llamo, para revisarlo en las pruebas
    private boolean seRegistroExtemporanea = false;
    private boolean seModificoAExtemporanea = false;

    public void agregarAsistencia(Asistencia asistencia) {
        asistencias.add(asistencia);
    }

    public List<Asistencia> getAsistencias() {
        return asistencias;
    }

    public boolean isSeRegistroExtemporanea() {
        return seRegistroExtemporanea;
    }

    public boolean isSeModificoAExtemporanea() {
        return seModificoAExtemporanea;
    }

    @Override
    public Optional<Asistencia> obtenerAsistencia(int idAsignacion, LocalDate fecha) {
        for (Asistencia asistencia : asistencias) {
            if (asistencia.getIdAsignacion() == idAsignacion && asistencia.getFecha().equals(fecha)) {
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
    public boolean registrarSalida(int idAsistencia, LocalTime horaSalida, EstadoAsistencia estado) {
        for (Asistencia asistencia : asistencias) {
            if (asistencia.getIdAsistencia() == idAsistencia) {
                asistencia.setHoraSalida(horaSalida);
                asistencia.setEstado(estado);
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
