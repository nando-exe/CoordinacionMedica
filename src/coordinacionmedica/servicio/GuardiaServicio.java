package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IGuardiaRepositorio;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.enumeracion.CampoGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoBajaGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoModificacionGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroGuardia;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author yajseel
 */
public class GuardiaServicio {

    private final IGuardiaRepositorio guardiaRepositorio;

    public GuardiaServicio(IGuardiaRepositorio guardiaRepositorio) {
        this.guardiaRepositorio = guardiaRepositorio;
    }

    /* Sección: registro de guardias */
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
        boolean esDuplicada = guardiaRepositorio.verificarSiExisteGuardiaActiva(
                guardia.obtenerNombre(), guardia.obtenerHorario());
        if (esDuplicada) {
            return ResultadoRegistroGuardia.GUARDIA_DUPLICADA;
        }
        guardia.establecerEstaActiva(true);
        guardiaRepositorio.guardarGuardia(guardia);
        return ResultadoRegistroGuardia.REGISTRADA;
    }

    /* Sección: consulta, modificación y baja de guardias */
    public List<Guardia> obtenerGuardiasActivas() throws SQLException {
        return guardiaRepositorio.obtenerGuardiasActivas();
    }

    public ResultadoModificacionGuardia modificarGuardia(Guardia original, Guardia modificada)
            throws SQLException {
        if (!obtenerCamposIncompletos(modificada).isEmpty()) {
            return ResultadoModificacionGuardia.CAMPOS_INCOMPLETOS;
        }
        eliminarEspaciosSobrantes(modificada);
        if (!verificarSiHayCambios(original, modificada)) {
            return ResultadoModificacionGuardia.SIN_CAMBIOS;
        }
        boolean esDuplicada = guardiaRepositorio.verificarSiExisteOtraGuardiaActiva(
                modificada.obtenerNombre(), modificada.obtenerHorario(),
                modificada.obtenerIdGuardia());
        if (esDuplicada) {
            return ResultadoModificacionGuardia.GUARDIA_DUPLICADA;
        }
        modificada.establecerEstaActiva(true);
        guardiaRepositorio.actualizarGuardia(modificada);
        return ResultadoModificacionGuardia.MODIFICADA;
    }

    public ResultadoBajaGuardia darDeBajaGuardia(int idGuardia) throws SQLException {
        if (!guardiaRepositorio.verificarSiGuardiaEstaActiva(idGuardia)) {
            return ResultadoBajaGuardia.GUARDIA_NO_DISPONIBLE;
        }
        guardiaRepositorio.darDeBajaGuardia(idGuardia);
        return ResultadoBajaGuardia.DADA_DE_BAJA;
    }

    /* Sección: validaciones auxiliares */
    private boolean verificarSiHayCambios(Guardia original, Guardia modificada) {
        return !original.obtenerNombre().equals(modificada.obtenerNombre()) ||
                !original.obtenerDescripcion().equals(modificada.obtenerDescripcion()) ||
                !original.obtenerHorario().equals(modificada.obtenerHorario());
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
