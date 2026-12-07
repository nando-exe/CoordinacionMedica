package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.Constancia;
import coordinacionmedica.servicio.entidad.enumeracion.EstadoValidacionConstancia;
import coordinacionmedica.servicio.interfaz.IConstanciaRepositorio;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author yajseel
 */
public class ConstanciaRepositorioFalso implements IConstanciaRepositorio {

    private final List<Constancia> constanciasAlmacenadas = new ArrayList<>();
    private int ultimoIdConstancia = 0;
    private int numeroDeValidaciones = 0;
    private int numeroDeRegistros = 0;
    private boolean debeFallarLaConexion = false;

    /* Sección: control del repositorio falso desde las pruebas */
    public Constancia agregarInscripcion(int idInscripcion, EstadoValidacionConstancia estado) {
        Constancia constancia = new Constancia();
        constancia.establecerIdInscripcion(idInscripcion);
        constancia.establecerNombreEstudiante("Estudiante " + idInscripcion);
        constancia.establecerMatricula("S2400000" + idInscripcion);
        constancia.establecerNombreCurso("Primeros auxilios");
        constancia.establecerPeriodo("2026-A");
        if (estado != null) {
            ultimoIdConstancia++;
            constancia.establecerIdConstancia(ultimoIdConstancia);
            constancia.establecerFolio("CONS-000" + idInscripcion);
            constancia.establecerFechaEmision("2026-11-20");
            constancia.establecerEstado(estado);
        }
        constanciasAlmacenadas.add(constancia);
        return constancia;
    }

    public void establecerDebeFallarLaConexion(boolean debeFallarLaConexion) {
        this.debeFallarLaConexion = debeFallarLaConexion;
    }

    public int obtenerNumeroDeValidaciones() {
        return numeroDeValidaciones;
    }

    public int obtenerNumeroDeRegistros() {
        return numeroDeRegistros;
    }

    /* Sección: implementación en memoria del repositorio */
    @Override
    public List<Constancia> consultarConstanciasDelCurso(int idCurso) throws SQLException {
        lanzarErrorSiDebeFallar();
        return new ArrayList<>(constanciasAlmacenadas);
    }

    @Override
    public void registrarConstancias(List<Constancia> constancias) throws SQLException {
        lanzarErrorSiDebeFallar();
        for (Constancia constancia : constancias) {
            ultimoIdConstancia++;
            constancia.establecerIdConstancia(ultimoIdConstancia);
            numeroDeRegistros++;
        }
    }

    @Override
    public List<Constancia> obtenerConstanciasPendientes() throws SQLException {
        List<Constancia> constanciasPendientes = new ArrayList<>();
        for (Constancia constancia : constanciasAlmacenadas) {
            if (constancia.obtenerEstado() == EstadoValidacionConstancia.PENDIENTE_DE_VALIDAR) {
                constanciasPendientes.add(constancia);
            }
        }
        return constanciasPendientes;
    }

    @Override
    public Constancia obtenerConstanciaPorId(int idConstancia) throws SQLException {
        for (Constancia constancia : constanciasAlmacenadas) {
            if (constancia.obtenerIdConstancia() == idConstancia) {
                return constancia;
            }
        }
        return null;
    }

    @Override
    public void validarConstancia(int idConstancia) throws SQLException {
        obtenerConstanciaPorId(idConstancia).establecerEstado(
                EstadoValidacionConstancia.VALIDADA);
        numeroDeValidaciones++;
    }

    private void lanzarErrorSiDebeFallar() throws SQLException {
        if (debeFallarLaConexion) {
            throw new SQLException("Error de conexion simulado");
        }
    }
}
