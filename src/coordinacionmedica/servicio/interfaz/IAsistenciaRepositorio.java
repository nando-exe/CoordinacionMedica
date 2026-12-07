package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.Asistencia;
import coordinacionmedica.servicio.entidad.enumeracion.EstadoAsistencia;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * @author andre
 */
public interface IAsistenciaRepositorio {

    /* Sección: consulta de asistencias */
    public Optional<Asistencia> obtenerAsistencia(int idAsignacion,
            LocalDate fecha) throws SQLException;

    public List<Asistencia> obtenerAsistencias(int idAsignacion) throws SQLException;

    /* Sección: registro y modificación de asistencias */
    public boolean registrarEntrada(Asistencia asistencia) throws SQLException;

    public boolean registrarSalida(int idAsistencia, LocalTime horaSalida,
            EstadoAsistencia estado) throws SQLException;

    public boolean registrarExtemporanea(Asistencia asistencia) throws SQLException;

    public boolean modificarAExtemporanea(Asistencia asistencia) throws SQLException;
}
