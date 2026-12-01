package coordinacionmedica.modelo.dao;

import coordinacionmedica.servicio.interfaz.IGuardiaRepository;
import coordinacionmedica.servicio.pojo.Guardia;
import java.util.ArrayList;
import java.util.List;

/**
 * Almacen en memoria de guardias, para usar mientras no exista la base de datos.
 * Cuando exista, se reemplaza por un GuardiaDAO con JDBC que implemente la misma interfaz.
 *
 * @author Lily Reyes Javier Yajseel
 */
public class GuardiaMemoriaDAO implements IGuardiaRepository {

    /* El almacen es estatico para que lo compartan las pantallas de CU-16 y CU-17, que
       crean cada una su propio DAO */
    private static final List<Guardia> GUARDIAS_ALMACENADAS = new ArrayList<>();
    private static int ultimoIdGuardia = 0;

    public static void reiniciarAlmacen() {
        GUARDIAS_ALMACENADAS.clear();
        ultimoIdGuardia = 0;
    }

    @Override
    public boolean verificarSiExisteGuardiaActiva(String nombre, String horario) {
        return verificarSiExisteOtraGuardiaActiva(nombre, horario, 0);
    }

    @Override
    public boolean verificarSiExisteOtraGuardiaActiva(String nombre, String horario,
            int idGuardia) {
        for (Guardia guardiaAlmacenada : GUARDIAS_ALMACENADAS) {
            if (guardiaAlmacenada.obtenerEstaActiva()
                    && guardiaAlmacenada.obtenerIdGuardia() != idGuardia
                    && guardiaAlmacenada.obtenerNombre().equalsIgnoreCase(nombre)
                    && guardiaAlmacenada.obtenerHorario().equalsIgnoreCase(horario)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean verificarSiGuardiaEstaActiva(int idGuardia) {
        Guardia guardiaAlmacenada = buscarGuardiaPorId(idGuardia);
        return guardiaAlmacenada != null && guardiaAlmacenada.obtenerEstaActiva();
    }

    @Override
    public List<Guardia> obtenerGuardiasActivas() {
        List<Guardia> guardiasActivas = new ArrayList<>();
        for (Guardia guardiaAlmacenada : GUARDIAS_ALMACENADAS) {
            if (guardiaAlmacenada.obtenerEstaActiva()) {
                guardiasActivas.add(copiarGuardia(guardiaAlmacenada));
            }
        }
        return guardiasActivas;
    }

    @Override
    public void guardarGuardia(Guardia guardia) {
        ultimoIdGuardia++;
        guardia.establecerIdGuardia(ultimoIdGuardia);
        GUARDIAS_ALMACENADAS.add(copiarGuardia(guardia));
    }

    @Override
    public void actualizarGuardia(Guardia guardia) {
        Guardia guardiaAlmacenada = buscarGuardiaPorId(guardia.obtenerIdGuardia());
        if (guardiaAlmacenada != null) {
            guardiaAlmacenada.establecerNombre(guardia.obtenerNombre());
            guardiaAlmacenada.establecerDescripcion(guardia.obtenerDescripcion());
            guardiaAlmacenada.establecerHorario(guardia.obtenerHorario());
        }
    }

    @Override
    public void darDeBajaGuardia(int idGuardia) {
        Guardia guardiaAlmacenada = buscarGuardiaPorId(idGuardia);
        if (guardiaAlmacenada != null) {
            guardiaAlmacenada.establecerEstaActiva(false);
        }
    }

    private Guardia buscarGuardiaPorId(int idGuardia) {
        for (Guardia guardiaAlmacenada : GUARDIAS_ALMACENADAS) {
            if (guardiaAlmacenada.obtenerIdGuardia() == idGuardia) {
                return guardiaAlmacenada;
            }
        }
        return null;
    }

    // Se entregan copias para que cambios fuera del DAO no alteren el almacen
    private Guardia copiarGuardia(Guardia guardia) {
        return new Guardia(guardia.obtenerIdGuardia(), guardia.obtenerNombre(),
                guardia.obtenerDescripcion(), guardia.obtenerHorario(),
                guardia.obtenerEstaActiva());
    }
}
