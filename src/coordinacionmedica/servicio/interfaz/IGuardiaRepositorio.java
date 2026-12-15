package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.EstudianteDeGuardia;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;

/**
 * @author yajseel
 */
public interface IGuardiaRepositorio {

    public boolean verificarSiExisteGuardiaActiva(String nombre, List<DiaSemana> dias,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException;

    public boolean verificarSiGuardiaEstaActiva(int idGuardia) throws SQLException;

    public List<EstudianteDeGuardia> obtenerEstudiantesDisponibles(List<DiaSemana> dias,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException;

    public boolean verificarSiEstudianteCubreHorario(int idEstudiante, DiaSemana dia,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException;

    public List<Guardia> obtenerGuardiasActivas() throws SQLException;

    public void guardarGuardia(Guardia guardia) throws SQLException;

    public void actualizarGuardia(Guardia guardia) throws SQLException;

    public boolean darDeBajaGuardia(int idGuardia) throws SQLException;
}
