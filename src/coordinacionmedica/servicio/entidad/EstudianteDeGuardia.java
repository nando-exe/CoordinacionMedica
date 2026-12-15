package coordinacionmedica.servicio.entidad;

/**
 * @author yajseel
 */
public class EstudianteDeGuardia {

    private final int idEstudiante;
    private final String matricula;
    private final String nombreCompleto;

    public EstudianteDeGuardia(int idEstudiante, String matricula, String nombreCompleto) {
        this.idEstudiante = idEstudiante;
        this.matricula = matricula;
        this.nombreCompleto = nombreCompleto;
    }

    public int obtenerIdEstudiante() {
        return idEstudiante;
    }

    public String obtenerMatricula() {
        return matricula;
    }

    public String obtenerNombreCompleto() {
        return nombreCompleto;
    }

    @Override
    public boolean equals(Object otroObjeto) {
        if (this == otroObjeto) {
            return true;
        }
        if (!(otroObjeto instanceof EstudianteDeGuardia)) {
            return false;
        }
        return idEstudiante == ((EstudianteDeGuardia) otroObjeto).idEstudiante;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idEstudiante);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + matricula + ")";
    }
}
