package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.ITutorRepositorio;
import coordinacionmedica.servicio.entidad.Tutor;
import java.sql.SQLException;
import java.util.List;

/**
 * @author andre
 */
public class TutorServicio {
    private final ITutorRepositorio tutorRepositorio;

    public TutorServicio(ITutorRepositorio tutorRepositorio) {
        this.tutorRepositorio = tutorRepositorio;
    }

    /* Sección: consulta de tutores */
    public List<Tutor> obtenerTutores() throws SQLException {
        return tutorRepositorio.obtenerTutores();
    }
}
