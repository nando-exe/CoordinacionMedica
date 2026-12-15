package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IGuardiaRepositorio;
import coordinacionmedica.servicio.entidad.EstudianteDeGuardia;
import coordinacionmedica.servicio.entidad.Guardia;
import coordinacionmedica.servicio.entidad.enumeracion.CampoGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoBajaGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoModificacionGuardia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroGuardia;
import java.sql.SQLException;
import java.time.LocalTime;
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
        if (!guardiaRepositorio.darDeBajaGuardia(idGuardia)) {
            return ResultadoBajaGuardia.GUARDIA_NO_DISPONIBLE;
        }
        return ResultadoBajaGuardia.DADA_DE_BAJA;
    }

    public List<EstudianteDeGuardia> obtenerEstudiantesDisponibles(List<DiaSemana> dias,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException {
        boolean horarioCompleto = !dias.isEmpty() && horaInicio != null && horaFin != null;
        if (!horarioCompleto || !horaFin.isAfter(horaInicio)) {
            return new ArrayList<>();
        }
        return guardiaRepositorio.obtenerEstudiantesDisponibles(dias, horaInicio, horaFin);
    }

    public List<DiaSemana> obtenerDiasFueraDelHorarioDelEstudiante(Guardia guardia)
            throws SQLException {
        List<DiaSemana> diasFueraDeHorario = new ArrayList<>();
        int idEstudiante = guardia.obtenerEstudiante().obtenerIdEstudiante();
        for (DiaSemana dia : guardia.obtenerDias()) {
            boolean cubreLaGuardia = guardiaRepositorio.verificarSiEstudianteCubreHorario(
                    idEstudiante, dia, guardia.obtenerHoraInicio(), guardia.obtenerHoraFin());
            if (!cubreLaGuardia) {
                diasFueraDeHorario.add(dia);
            }
        }
        return diasFueraDeHorario;
    }

    private boolean verificarSiRangoDeHorasEsValido(Guardia guardia) {
        return guardia.obtenerHoraFin().isAfter(guardia.obtenerHoraInicio());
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
