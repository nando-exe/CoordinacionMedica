package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IConstanciaRevisionRepository;
import coordinacionmedica.servicio.pojo.ConstanciaRevision;
import coordinacionmedica.servicio.pojo.enumeraciones.EstadoValidacionConstancia;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoValidacionConstancia;
import java.sql.SQLException;
import java.util.List;

/**
 * Reglas de negocio de la validacion de constancias.
 *
 * @author Lily Reyes Javier Yajseel
 */
public class ConstanciaRevisionService {

    private final IConstanciaRevisionRepository constanciaRepository;

    public ConstanciaRevisionService(IConstanciaRevisionRepository constanciaRepository) {
        this.constanciaRepository = constanciaRepository;
    }

    public List<ConstanciaRevision> obtenerConstanciasPendientes() throws SQLException {
        return constanciaRepository.obtenerConstanciasPendientes();
    }

    /**
     * Valida la constancia solo si sigue PENDIENTE_DE_VALIDAR (FA02).
     */
    public ResultadoValidacionConstancia validarConstancia(int idConstancia)
            throws SQLException {
        ConstanciaRevision constancia = constanciaRepository.obtenerConstanciaPorId(
                idConstancia);
        boolean sigueSiendoPendiente = constancia != null
                && constancia.obtenerEstado() == EstadoValidacionConstancia.PENDIENTE_DE_VALIDAR;
        if (!sigueSiendoPendiente) {
            return ResultadoValidacionConstancia.CONSTANCIA_NO_PENDIENTE;
        }
        constanciaRepository.validarConstancia(idConstancia);
        return ResultadoValidacionConstancia.VALIDADA;
    }
}
