package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IGuardiaRepository;
import coordinacionmedica.servicio.pojo.Guardia;
import coordinacionmedica.servicio.pojo.enumeraciones.CampoGuardia;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoBajaGuardia;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoModificacionGuardia;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoRegistroGuardia;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reglas de negocio de las guardias.
 *
 * @author Lily Reyes Javier Yajseel
 */
public class GuardiaService {

    private final IGuardiaRepository guardiaRepository;

    public GuardiaService(IGuardiaRepository guardiaRepository) {
        this.guardiaRepository = guardiaRepository;
    }

    public List<CampoGuardia> obtenerCamposIncompletos(Guardia guardia) {
        List<CampoGuardia> camposIncompletos = new ArrayList<>();
        if (verificarSiEstaVacio(guardia.obtenerNombre())) {
            camposIncompletos.add(CampoGuardia.NOMBRE);
        }
        if (verificarSiEstaVacio(guardia.obtenerDescripcion())) {
            camposIncompletos.add(CampoGuardia.DESCRIPCION);
        }
        if (verificarSiEstaVacio(guardia.obtenerHorario())) {
            camposIncompletos.add(CampoGuardia.HORARIO);
        }
        return camposIncompletos;
    }

    public ResultadoRegistroGuardia registrarGuardia(Guardia guardia) throws SQLException {
        if (!obtenerCamposIncompletos(guardia).isEmpty()) {
            return ResultadoRegistroGuardia.CAMPOS_INCOMPLETOS;
        }
        eliminarEspaciosSobrantes(guardia);
        boolean esDuplicada = guardiaRepository.verificarSiExisteGuardiaActiva(
                guardia.obtenerNombre(), guardia.obtenerHorario());
        if (esDuplicada) {
            return ResultadoRegistroGuardia.GUARDIA_DUPLICADA;
        }
        guardia.establecerEstaActiva(true);
        guardiaRepository.guardarGuardia(guardia);
        return ResultadoRegistroGuardia.REGISTRADA;
    }

    public List<Guardia> obtenerGuardiasActivas() throws SQLException {
        return guardiaRepository.obtenerGuardiasActivas();
    }

    /**
     * Modifica una guardia. Revisa, en este orden: campos completos, que haya cambios
     * respecto a la original y que no choque con otra guardia activa.
     */
    public ResultadoModificacionGuardia modificarGuardia(Guardia original, Guardia modificada)
            throws SQLException {
        if (!obtenerCamposIncompletos(modificada).isEmpty()) {
            return ResultadoModificacionGuardia.CAMPOS_INCOMPLETOS;
        }
        eliminarEspaciosSobrantes(modificada);
        if (!verificarSiHayCambios(original, modificada)) {
            return ResultadoModificacionGuardia.SIN_CAMBIOS;
        }
        boolean esDuplicada = guardiaRepository.verificarSiExisteOtraGuardiaActiva(
                modificada.obtenerNombre(), modificada.obtenerHorario(),
                modificada.obtenerIdGuardia());
        if (esDuplicada) {
            return ResultadoModificacionGuardia.GUARDIA_DUPLICADA;
        }
        modificada.establecerEstaActiva(true);
        guardiaRepository.actualizarGuardia(modificada);
        return ResultadoModificacionGuardia.MODIFICADA;
    }

    public ResultadoBajaGuardia darDeBajaGuardia(int idGuardia) throws SQLException {
        if (!guardiaRepository.verificarSiGuardiaEstaActiva(idGuardia)) {
            return ResultadoBajaGuardia.GUARDIA_NO_DISPONIBLE;
        }
        guardiaRepository.darDeBajaGuardia(idGuardia);
        return ResultadoBajaGuardia.DADA_DE_BAJA;
    }

    private boolean verificarSiHayCambios(Guardia original, Guardia modificada) {
        return !original.obtenerNombre().equals(modificada.obtenerNombre())
                || !original.obtenerDescripcion().equals(modificada.obtenerDescripcion())
                || !original.obtenerHorario().equals(modificada.obtenerHorario());
    }

    private boolean verificarSiEstaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    /* Se recortan los espacios antes de comparar para que "Urgencias " y "Urgencias"
       cuenten como la misma guardia */
    private void eliminarEspaciosSobrantes(Guardia guardia) {
        guardia.establecerNombre(guardia.obtenerNombre().trim());
        guardia.establecerDescripcion(guardia.obtenerDescripcion().trim());
        guardia.establecerHorario(guardia.obtenerHorario().trim());
    }
}
