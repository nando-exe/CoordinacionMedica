package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IGuardiaRepositorio;
import coordinacionmedica.servicio.entidad.Guardia;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author yajseel
 */
public class GuardiaRepositorioFalso implements IGuardiaRepositorio {

    private final List<Guardia> guardiasAlmacenadas = new ArrayList<>();
    private int ultimoIdGuardia = 0;
    private boolean debeFallarLaConexion = false;
    private int numeroDeEscrituras = 0;

    /* Sección: control del repositorio falso desde las pruebas */
    public void establecerDebeFallarLaConexion(boolean debeFallarLaConexion) {
        this.debeFallarLaConexion = debeFallarLaConexion;
    }

    public int obtenerNumeroDeEscrituras() {
        return numeroDeEscrituras;
    }

    public Guardia obtenerGuardiaAlmacenada(int idGuardia) {
        for (Guardia guardiaAlmacenada : guardiasAlmacenadas) {
            if (guardiaAlmacenada.obtenerIdGuardia() == idGuardia) {
                return guardiaAlmacenada;
            }
        }
        return null;
    }

    /* Sección: implementación en memoria del repositorio */
    @Override
    public boolean verificarSiExisteGuardiaActiva(String nombre, String horario)
            throws SQLException {
        return verificarSiExisteOtraGuardiaActiva(nombre, horario, 0);
    }

    @Override
    public boolean verificarSiExisteOtraGuardiaActiva(String nombre, String horario,
            int idGuardia) throws SQLException {
        lanzarErrorSiDebeFallar();
        for (Guardia guardiaAlmacenada : guardiasAlmacenadas) {
            if (guardiaAlmacenada.obtenerEstaActiva() &&
                    guardiaAlmacenada.obtenerIdGuardia() != idGuardia &&
                    guardiaAlmacenada.obtenerNombre().equalsIgnoreCase(nombre) &&
                    guardiaAlmacenada.obtenerHorario().equalsIgnoreCase(horario)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean verificarSiGuardiaEstaActiva(int idGuardia) throws SQLException {
        lanzarErrorSiDebeFallar();
        Guardia guardiaAlmacenada = obtenerGuardiaAlmacenada(idGuardia);
        return guardiaAlmacenada != null && guardiaAlmacenada.obtenerEstaActiva();
    }

    @Override
    public List<Guardia> obtenerGuardiasActivas() throws SQLException {
        lanzarErrorSiDebeFallar();
        List<Guardia> guardiasActivas = new ArrayList<>();
        for (Guardia guardiaAlmacenada : guardiasAlmacenadas) {
            if (guardiaAlmacenada.obtenerEstaActiva()) {
                guardiasActivas.add(guardiaAlmacenada);
            }
        }
        return guardiasActivas;
    }

    @Override
    public void guardarGuardia(Guardia guardia) throws SQLException {
        lanzarErrorSiDebeFallar();
        ultimoIdGuardia++;
        guardia.establecerIdGuardia(ultimoIdGuardia);
        guardiasAlmacenadas.add(new Guardia(ultimoIdGuardia, guardia.obtenerNombre(),
                guardia.obtenerDescripcion(), guardia.obtenerHorario(),
                guardia.obtenerEstaActiva()));
        numeroDeEscrituras++;
    }

    @Override
    public void actualizarGuardia(Guardia guardia) throws SQLException {
        lanzarErrorSiDebeFallar();
        Guardia guardiaAlmacenada = obtenerGuardiaAlmacenada(guardia.obtenerIdGuardia());
        guardiaAlmacenada.establecerNombre(guardia.obtenerNombre());
        guardiaAlmacenada.establecerDescripcion(guardia.obtenerDescripcion());
        guardiaAlmacenada.establecerHorario(guardia.obtenerHorario());
        numeroDeEscrituras++;
    }

    @Override
    public void darDeBajaGuardia(int idGuardia) throws SQLException {
        lanzarErrorSiDebeFallar();
        obtenerGuardiaAlmacenada(idGuardia).establecerEstaActiva(false);
        numeroDeEscrituras++;
    }

    private void lanzarErrorSiDebeFallar() throws SQLException {
        if (debeFallarLaConexion) {
            throw new SQLException("Error de conexion simulado");
        }
    }
}
