package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.Constancia;
import coordinacionmedica.servicio.entidad.enumeracion.EstadoValidacionConstancia;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoValidacionConstancia;
import coordinacionmedica.servicio.interfaz.IConstanciaRepositorio;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * @author yajseel
 */
public class ConstanciaServicio {

    private static final String FORMATO_FOLIO = "CONS-%04d";

    private final IConstanciaRepositorio constanciaRepositorio;

    public ConstanciaServicio(IConstanciaRepositorio constanciaRepositorio) {
        this.constanciaRepositorio = constanciaRepositorio;
    }

    /* Sección: generación de constancias */
    public List<Constancia> obtenerConstanciasDelCurso(int idCurso) throws SQLException {
        return constanciaRepositorio.consultarConstanciasDelCurso(idCurso);
    }

    public List<Constancia> generarConstancias(List<Constancia> seleccionadas)
            throws SQLException {
        List<Constancia> porGenerar = new ArrayList<>();
        String fechaHoy = LocalDate.now().toString();
        for (Constancia seleccionada : seleccionadas) {
            if (!seleccionada.verificarSiFueGenerada()) {
                seleccionada.establecerFolio(generarFolio(seleccionada.obtenerIdInscripcion()));
                seleccionada.establecerFechaEmision(fechaHoy);
                seleccionada.establecerEstado(EstadoValidacionConstancia.PENDIENTE_DE_VALIDAR);
                porGenerar.add(seleccionada);
            }
        }
        if (!porGenerar.isEmpty()) {
            constanciaRepositorio.registrarConstancias(porGenerar);
        }
        return porGenerar;
    }

    // Se usa el identificador de la inscripcion porque cada una tiene a lo
    // mas una constancia; asi el folio no se repite
    public String generarFolio(int idInscripcion) {
        return String.format(FORMATO_FOLIO, idInscripcion);
    }

    /* Sección: validación de constancias */
    public List<Constancia> obtenerConstanciasPendientes() throws SQLException {
        return constanciaRepositorio.obtenerConstanciasPendientes();
    }

    public Constancia obtenerConstancia(int idConstancia) throws SQLException {
        return constanciaRepositorio.obtenerConstanciaPorId(idConstancia);
    }

    public ResultadoValidacionConstancia validarConstancia(int idConstancia)
            throws SQLException {
        Constancia constancia = constanciaRepositorio.obtenerConstanciaPorId(idConstancia);
        boolean sigueSiendoPendiente = constancia != null &&
                constancia.obtenerEstado() == EstadoValidacionConstancia.PENDIENTE_DE_VALIDAR;
        if (!sigueSiendoPendiente) {
            return ResultadoValidacionConstancia.CONSTANCIA_NO_PENDIENTE;
        }
        constanciaRepositorio.validarConstancia(idConstancia);
        return ResultadoValidacionConstancia.VALIDADA;
    }
}
