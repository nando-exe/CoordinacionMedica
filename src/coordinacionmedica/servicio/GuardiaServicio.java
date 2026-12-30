package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IGuardiaRepositorio;
import coordinacionmedica.servicio.entidad.EstudianteDeGuardia;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.Horario;
import coordinacionmedica.servicio.entidad.TramoDeGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.CampoGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoBajaGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoModificacionGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroGuardia;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author yajseel
 */
public class GuardiaServicio {

    private final IGuardiaRepositorio guardiaRepositorio;

    public GuardiaServicio(IGuardiaRepositorio guardiaRepositorio) {
        this.guardiaRepositorio = guardiaRepositorio;
    }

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
        if (guardia.obtenerEstudiante() == null) {
            camposIncompletos.add(CampoGuardia.ESTUDIANTE);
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
        if (!obtenerDiasFueraDelHorarioDelEstudiante(guardia).isEmpty()) {
            return ResultadoRegistroGuardia.ESTUDIANTE_FUERA_DE_HORARIO;
        }
        if (guardiaRepositorio.verificarSiExisteOtraGuardiaIgual(guardia)) {
            return ResultadoRegistroGuardia.GUARDIA_DUPLICADA;
        }
        if (buscarGuardiaQueChocaConElEstudiante(guardia) != null) {
            return ResultadoRegistroGuardia.ESTUDIANTE_CON_GUARDIA;
        }
        guardia.establecerEstaActiva(true);
        guardiaRepositorio.guardarGuardia(guardia);
        return ResultadoRegistroGuardia.REGISTRADA;
    }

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
        if (!obtenerDiasFueraDelHorarioDelEstudiante(modificada).isEmpty()) {
            return ResultadoModificacionGuardia.ESTUDIANTE_FUERA_DE_HORARIO;
        }
        if (buscarGuardiaQueChocaConElEstudiante(modificada) != null) {
            return ResultadoModificacionGuardia.ESTUDIANTE_CON_GUARDIA;
        }
        if (!verificarSiHayCambios(original, modificada)) {
            return ResultadoModificacionGuardia.SIN_CAMBIOS;
        }
        if (guardiaRepositorio.verificarSiExisteOtraGuardiaIgual(modificada)) {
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
        if (!guardiaRepositorio.darDeBajaGuardia(idGuardia)) {
            return ResultadoBajaGuardia.GUARDIA_NO_DISPONIBLE;
        }
        return ResultadoBajaGuardia.DADA_DE_BAJA;
    }

    public List<EstudianteDeGuardia> obtenerEstudiantesDisponibles(Guardia guardia)
            throws SQLException {
        Map<EstudianteDeGuardia, List<Horario>> horariosPorEstudiante =
                guardiaRepositorio.obtenerHorariosDeEstudiantes();
        boolean horarioCompleto = !guardia.obtenerDias().isEmpty() &&
                guardia.obtenerHoraInicio() != null && guardia.obtenerHoraFin() != null;
        if (!horarioCompleto) {
            return new ArrayList<>(horariosPorEstudiante.keySet());
        }
        if (!verificarSiRangoDeHorasEsValido(guardia)) {
            return new ArrayList<>();
        }
        List<Guardia> guardiasActivas = guardiaRepositorio.obtenerGuardiasActivas();
        List<EstudianteDeGuardia> disponibles = new ArrayList<>();
        for (Map.Entry<EstudianteDeGuardia, List<Horario>> entrada :
                horariosPorEstudiante.entrySet()) {
            boolean cubreLaGuardia = verificarSiHorarioCubreTramos(entrada.getValue(),
                    guardia.obtenerTramos());
            if (cubreLaGuardia &&
                    buscarGuardiaQueChoca(guardia, entrada.getKey(), guardiasActivas) == null) {
                disponibles.add(entrada.getKey());
            }
        }
        return disponibles;
    }

    public List<Horario> obtenerHorarioDeClases(EstudianteDeGuardia estudiante)
            throws SQLException {
        return guardiaRepositorio.obtenerHorarioDeClases(estudiante.obtenerIdEstudiante());
    }

    public List<Guardia> obtenerOtrasGuardiasDelEstudiante(Guardia guardia)
            throws SQLException {
        List<Guardia> otrasGuardias = new ArrayList<>();
        for (Guardia otraGuardia : guardiaRepositorio.obtenerGuardiasActivas()) {
            boolean esOtraGuardiaDelEstudiante =
                    otraGuardia.obtenerIdGuardia() != guardia.obtenerIdGuardia() &&
                    guardia.obtenerEstudiante().equals(otraGuardia.obtenerEstudiante());
            if (esOtraGuardiaDelEstudiante) {
                otrasGuardias.add(otraGuardia);
            }
        }
        return otrasGuardias;
    }

    public Guardia buscarGuardiaQueChocaConElEstudiante(Guardia guardia) throws SQLException {
        return buscarGuardiaQueChoca(guardia, guardia.obtenerEstudiante(),
                guardiaRepositorio.obtenerGuardiasActivas());
    }

    private Guardia buscarGuardiaQueChoca(Guardia guardia, EstudianteDeGuardia estudiante,
            List<Guardia> guardiasActivas) {
        for (Guardia otraGuardia : guardiasActivas) {
            boolean esOtraGuardiaDelEstudiante =
                    otraGuardia.obtenerIdGuardia() != guardia.obtenerIdGuardia() &&
                    estudiante.equals(otraGuardia.obtenerEstudiante());
            if (esOtraGuardiaDelEstudiante && verificarSiSeEnciman(guardia, otraGuardia)) {
                return otraGuardia;
            }
        }
        return null;
    }

    private boolean verificarSiSeEnciman(Guardia guardia, Guardia otraGuardia) {
        List<TramoDeGuardia> otrosTramos = otraGuardia.obtenerTramos();
        for (TramoDeGuardia tramo : guardia.obtenerTramos()) {
            for (TramoDeGuardia otroTramo : otrosTramos) {
                if (tramo.verificarSiSeEnciman(otroTramo)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean verificarSiHorarioCubreTramos(List<Horario> horarioDeClases,
            List<TramoDeGuardia> tramos) {
        for (TramoDeGuardia tramo : tramos) {
            if (!verificarSiHorarioCubreTramo(horarioDeClases, tramo)) {
                return false;
            }
        }
        return true;
    }

    private boolean verificarSiHorarioCubreTramo(List<Horario> horarioDeClases,
            TramoDeGuardia tramo) {
        for (Horario horario : horarioDeClases) {
            if (tramo.verificarSiCabeEn(horario)) {
                return true;
            }
        }
        return false;
    }

    public List<DiaSemana> obtenerDiasFueraDelHorarioDelEstudiante(Guardia guardia)
            throws SQLException {
        List<DiaSemana> diasFueraDeHorario = new ArrayList<>();
        List<Horario> horarioDeClases = guardiaRepositorio.obtenerHorarioDeClases(
                guardia.obtenerEstudiante().obtenerIdEstudiante());
        for (DiaSemana dia : guardia.obtenerDias()) {
            Guardia guardiaDelDia = new Guardia(guardia.obtenerIdGuardia(),
                    guardia.obtenerNombre(), guardia.obtenerDescripcion(),
                    Collections.singletonList(dia), guardia.obtenerHoraInicio(),
                    guardia.obtenerHoraFin(), guardia.obtenerEstaActiva());
            if (!verificarSiHorarioCubreTramos(horarioDeClases, guardiaDelDia.obtenerTramos())) {
                diasFueraDeHorario.add(dia);
            }
        }
        return diasFueraDeHorario;
    }

    private boolean verificarSiRangoDeHorasEsValido(Guardia guardia) {
        return !guardia.obtenerHoraFin().equals(guardia.obtenerHoraInicio());
    }

    private boolean verificarSiHayCambios(Guardia original, Guardia modificada) {
        return !original.obtenerNombre().equals(modificada.obtenerNombre()) ||
                !original.obtenerDescripcion().equals(modificada.obtenerDescripcion()) ||
                !original.obtenerDias().equals(modificada.obtenerDias()) ||
                !original.obtenerHoraInicio().equals(modificada.obtenerHoraInicio()) ||
                !original.obtenerHoraFin().equals(modificada.obtenerHoraFin()) ||
                !original.obtenerEstudiante().equals(modificada.obtenerEstudiante());
    }

    private boolean verificarSiEstaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private void eliminarEspaciosSobrantes(Guardia guardia) {
        guardia.establecerNombre(guardia.obtenerNombre().trim());
        guardia.establecerDescripcion(guardia.obtenerDescripcion().trim());
    }
}
