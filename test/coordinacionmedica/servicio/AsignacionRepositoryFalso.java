package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IAsignacionRepository;
import coordinacionmedica.servicio.pojo.Asignacion;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Repositorio falso para las pruebas: no usa la base de datos,
 * regresa la asignacion que se le indique (o ninguna).
 *
 * @author andre
 */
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
