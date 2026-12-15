package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IPersonalRepositorio;
import coordinacionmedica.servicio.entidad.IntegrantePersonal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author yajseel
 */
public class PersonalRepositorioFalso implements IPersonalRepositorio {

    private final List<IntegrantePersonal> personalAlmacenado = new ArrayList<>();
    private final Map<Integer, Integer> estudiantesPorTutor = new HashMap<>();
    private int ultimoIdPersonal = 0;
    private int numeroDeEscrituras = 0;

    public void asignarEstudiantesActivos(int idPersonal, int numeroDeEstudiantes) {
        estudiantesPorTutor.put(idPersonal, numeroDeEstudiantes);
    }

    public int obtenerNumeroDeEscrituras() {
        return numeroDeEscrituras;
    }

    @Override
    public boolean verificarSiExisteCorreo(String correo) throws SQLException {
        for (IntegrantePersonal integrante : personalAlmacenado) {
            if (integrante.obtenerCorreo().equalsIgnoreCase(correo)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean verificarSiExisteNombreUsuario(String nombreUsuario) throws SQLException {
        for (IntegrantePersonal integrante : personalAlmacenado) {
            if (integrante.obtenerNombreUsuario().equalsIgnoreCase(nombreUsuario)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void guardarPersonal(IntegrantePersonal personal) throws SQLException {
        ultimoIdPersonal++;
        personal.establecerIdPersonal(ultimoIdPersonal);
        personalAlmacenado.add(personal);
        numeroDeEscrituras++;
    }

    @Override
    public void marcarCredencialesComoEnviadas(int idPersonal) throws SQLException {
        obtenerPersonalPorId(idPersonal).establecerCredencialesEnviadas(true);
    }

    @Override
    public List<IntegrantePersonal> obtenerPersonalActivo() throws SQLException {
        List<IntegrantePersonal> personalActivo = new ArrayList<>();
        for (IntegrantePersonal integrante : personalAlmacenado) {
            if (integrante.obtenerEstaActivo()) {
                personalActivo.add(integrante);
            }
        }
        return personalActivo;
    }

    @Override
    public IntegrantePersonal obtenerPersonalPorId(int idPersonal) throws SQLException {
        for (IntegrantePersonal integrante : personalAlmacenado) {
            if (integrante.obtenerIdPersonal() == idPersonal) {
                return integrante;
            }
        }
        return null;
    }

    @Override
    public boolean verificarSiExisteCorreoEnOtroIntegranteActivo(String correo,
            int idPersonal) throws SQLException {
        for (IntegrantePersonal integrante : personalAlmacenado) {
            if (integrante.obtenerEstaActivo() && integrante.obtenerIdPersonal() != idPersonal &&
                    integrante.obtenerCorreo().equalsIgnoreCase(correo)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int contarEstudiantesActivosAsignados(int idTutor) throws SQLException {
        return estudiantesPorTutor.getOrDefault(idTutor, 0);
    }

    @Override
    public void actualizarPersonal(IntegrantePersonal personal) throws SQLException {
        IntegrantePersonal integrante = obtenerPersonalPorId(personal.obtenerIdPersonal());
        integrante.establecerNombre(personal.obtenerNombre());
        integrante.establecerApellidoPaterno(personal.obtenerApellidoPaterno());
        integrante.establecerApellidoMaterno(personal.obtenerApellidoMaterno());
        integrante.establecerCorreo(personal.obtenerCorreo());
        integrante.establecerRol(personal.obtenerRol());
        integrante.establecerEspecialidad(personal.obtenerEspecialidad());
        numeroDeEscrituras++;
    }

    @Override
    public boolean darDeBajaPersonal(int idPersonal) throws SQLException {
        IntegrantePersonal integrante = obtenerPersonalPorId(idPersonal);
        if (integrante == null || !integrante.obtenerEstaActivo()) {
            return false;
        }
        integrante.establecerEstaActivo(false);
        numeroDeEscrituras++;
        return true;
    }
}
