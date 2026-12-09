package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IGuardiaRepositorio;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.enumeracion.CampoGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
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
        if (guardia.obtenerDias().isEmpty() || guardia.obtenerHoraInicio() == null ||
                guardia.obtenerHoraFin() == null) {
            camposIncompletos.add(CampoGuardia.HORARIO);
        }
        return camposIncompletos;
    }

    public ResultadoRegistroGuardia registrarGuardia(Guardia guardia) throws SQLException {
        if (!obtenerCamposIncompletos(guardia).isEmpty()) {
            return ResultadoRegistroGuardia.CAMPOS_INCOMPLETOS;
        }
        eliminarEspaciosSobrantes(guardia);
        if (!verificarSiRangoDeHorasEsValido(guardia)) {
            return ResultadoRegistroGuardia.HORARIO_INVALIDO;
        }
        if (!obtenerDiasSinClases(guardia).isEmpty()) {
            return ResultadoRegistroGuardia.HORARIO_SIN_CLASES;
        }
        boolean esDuplicada = guardiaRepositorio.verificarSiExisteGuardiaActiva(
                guardia.obtenerNombre(), guardia.obtenerDias(), guardia.obtenerHoraInicio(),
                guardia.obtenerHoraFin());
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
        if (!verificarSiRangoDeHorasEsValido(modificada)) {
            return ResultadoModificacionGuardia.HORARIO_INVALIDO;
        }
        if (!obtenerDiasSinClases(modificada).isEmpty()) {
            return ResultadoModificacionGuardia.HORARIO_SIN_CLASES;
        }
        if (!verificarSiHayCambios(original, modificada)) {
            return ResultadoModificacionGuardia.SIN_CAMBIOS;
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

    /* Sección: coincidencia con el horario de clases de los estudiantes */
    /* No puede haber guardia donde no hay clases: cada día elegido debe quedar dentro del
       horario de clases de al menos un estudiante con asignación activa. Es parte de la
       validación del campo Horario, por eso se atiende con el flujo de campos incompletos
       (FA03 de CU-16 y FA02 de CU-17) */
    public List<DiaSemana> obtenerDiasSinClases(Guardia guardia) throws SQLException {
        List<DiaSemana> diasSinClases = new ArrayList<>();
        for (DiaSemana dia : guardia.obtenerDias()) {
            boolean hayClases = guardiaRepositorio.verificarSiHayClasesEnHorario(dia,
                    guardia.obtenerHoraInicio(), guardia.obtenerHoraFin());
            if (!hayClases) {
                diasSinClases.add(dia);
            }
        }
        return diasSinClases;
    }

    /* Sección: validaciones auxiliares */
    private boolean verificarSiRangoDeHorasEsValido(Guardia guardia) {
        return guardia.obtenerHoraFin().isAfter(guardia.obtenerHoraInicio());
    }

    private boolean verificarSiHayCambios(Guardia original, Guardia modificada) {
        return !original.obtenerNombre().equals(modificada.obtenerNombre()) ||
                !original.obtenerDescripcion().equals(modificada.obtenerDescripcion()) ||
                !original.obtenerDias().equals(modificada.obtenerDias()) ||
                !original.obtenerHoraInicio().equals(modificada.obtenerHoraInicio()) ||
                !original.obtenerHoraFin().equals(modificada.obtenerHoraFin());
    }

    private boolean verificarSiEstaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    /* Se recortan los espacios antes de comparar para que "Urgencias " y "Urgencias"
       cuenten como la misma guardia */
    private void eliminarEspaciosSobrantes(Guardia guardia) {
        guardia.establecerNombre(guardia.obtenerNombre().trim());
        guardia.establecerDescripcion(guardia.obtenerDescripcion().trim());
    }
}
