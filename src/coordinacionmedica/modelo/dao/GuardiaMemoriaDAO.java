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
        for (Guardia guardiaAlmacenada : GUARDIAS_ALMACENADAS) {
            if (guardiaAlmacenada.obtenerEstaActiva()
                    && guardiaAlmacenada.obtenerNombre().equalsIgnoreCase(nombre)
                    && guardiaAlmacenada.obtenerHorario().equalsIgnoreCase(horario)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void guardarGuardia(Guardia guardia) {
        ultimoIdGuardia++;
        guardia.establecerIdGuardia(ultimoIdGuardia);
        GUARDIAS_ALMACENADAS.add(copiarGuardia(guardia));
    }

    // Se guarda una copia para que cambios posteriores al objeto original no alteren el almacen
    private Guardia copiarGuardia(Guardia guardia) {
        return new Guardia(guardia.obtenerIdGuardia(), guardia.obtenerNombre(),
                guardia.obtenerDescripcion(), guardia.obtenerHorario(),
                guardia.obtenerEstaActiva());
    }
}
