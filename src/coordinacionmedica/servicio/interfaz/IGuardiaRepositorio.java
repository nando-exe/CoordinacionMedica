package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.EstudianteDeGuardia;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.Horario;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * @author yajseel
 */
public interface IGuardiaRepositorio {

    public boolean verificarSiExisteOtraGuardiaIgual(Guardia guardia) throws SQLException;

    public boolean verificarSiGuardiaEstaActiva(int idGuardia) throws SQLException;

    public Map<EstudianteDeGuardia, List<Horario>> obtenerHorariosDeEstudiantes()
            throws SQLException;

    public List<Horario> obtenerHorarioDeClases(int idEstudiante) throws SQLException;

    public List<Guardia> obtenerGuardiasActivas() throws SQLException;

    public void guardarGuardia(Guardia guardia) throws SQLException;

    public void actualizarGuardia(Guardia guardia) throws SQLException;

    public boolean darDeBajaGuardia(int idGuardia) throws SQLException;
}
