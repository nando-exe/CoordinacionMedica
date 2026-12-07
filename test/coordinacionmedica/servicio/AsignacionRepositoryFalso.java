package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IAsignacionRepository;
import coordinacionmedica.servicio.pojo.Asignacion;
import java.time.LocalDate;
import java.util.Optional;


public class AsignacionRepositoryFalso implements IAsignacionRepository {
    private Asignacion asignacion;

    public void setAsignacion(Asignacion asignacion) {
        this.asignacion = asignacion;
    }

    @Override
    public Optional<Asignacion> obtenerAsignacionActiva(int idEstudiante, LocalDate fecha) {
        if (asignacion == null) {
            return Optional.empty();
        }
        return Optional.of(asignacion);
    }
}
