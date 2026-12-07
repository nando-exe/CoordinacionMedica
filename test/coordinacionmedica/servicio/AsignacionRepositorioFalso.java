package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IAsignacionRepositorio;
import coordinacionmedica.servicio.entidad.Asignacion;
import java.time.LocalDate;
import java.util.Optional;

/**
 * @author andre
 */
public class AsignacionRepositorioFalso implements IAsignacionRepositorio {
    private Asignacion asignacion;

    /* Sección: control del repositorio falso desde las pruebas */
    public void establecerAsignacion(Asignacion asignacion) {
        this.asignacion = asignacion;
    }

    /* Sección: implementación en memoria del repositorio */
    @Override
    public Optional<Asignacion> obtenerAsignacionActiva(int idEstudiante, LocalDate fecha) {
        if (asignacion == null) {
            return Optional.empty();
        }
        return Optional.of(asignacion);
    }
}
