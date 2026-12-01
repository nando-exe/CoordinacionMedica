package coordinacionmedica.modelo.dao;

import coordinacionmedica.servicio.interfaz.IConstanciaRevisionRepository;
import coordinacionmedica.servicio.pojo.ConstanciaRevision;
import coordinacionmedica.servicio.pojo.enumeraciones.EstadoValidacionConstancia;
import java.util.ArrayList;
import java.util.List;

/**
 * Almacen en memoria de constancias, para usar mientras no exista la base de datos ni el
 * CU-15. Cuando existan, se reemplaza por un ConstanciaDAO con JDBC que implemente la misma
 * interfaz y se elimina cargarConstanciasDeEjemplo.
 *
 * @author Lily Reyes Javier Yajseel
 */
public class ConstanciaRevisionMemoriaDAO implements IConstanciaRevisionRepository {

    private static final List<ConstanciaRevision> CONSTANCIAS_ALMACENADAS = new ArrayList<>();

    static {
        cargarConstanciasDeEjemplo();
    }

    /**
     * Deja el almacen vacio (las pruebas parten de aqui).
     */
    public static void reiniciarAlmacen() {
        CONSTANCIAS_ALMACENADAS.clear();
    }

    public static void agregarConstancia(ConstanciaRevision constancia) {
        CONSTANCIAS_ALMACENADAS.add(copiarConstancia(constancia));
    }

    // Datos inventados para poder probar la pantalla antes de que exista el CU-15
    private static void cargarConstanciasDeEjemplo() {
        agregarConstancia(new ConstanciaRevision(1, "CONS-0001", "Mariana Torres Díaz",
                "Reanimación cardiopulmonar", "2026-A", "2026-11-20",
                EstadoValidacionConstancia.PENDIENTE_DE_VALIDAR));
        agregarConstancia(new ConstanciaRevision(2, "CONS-0002", "Carlos Méndez Ruiz",
                "Manejo de vía aérea", "2026-A", "2026-11-21",
                EstadoValidacionConstancia.PENDIENTE_DE_VALIDAR));
        agregarConstancia(new ConstanciaRevision(3, "CONS-0003", "Sofía Herrera Gil",
                "Soporte vital avanzado", "2026-A", "2026-11-22",
                EstadoValidacionConstancia.PENDIENTE_DE_VALIDAR));
    }

    @Override
    public List<ConstanciaRevision> obtenerConstanciasPendientes() {
        List<ConstanciaRevision> pendientes = new ArrayList<>();
        for (ConstanciaRevision constanciaAlmacenada : CONSTANCIAS_ALMACENADAS) {
            if (constanciaAlmacenada.obtenerEstado()
                    == EstadoValidacionConstancia.PENDIENTE_DE_VALIDAR) {
                pendientes.add(copiarConstancia(constanciaAlmacenada));
            }
        }
        return pendientes;
    }

    @Override
    public ConstanciaRevision obtenerConstanciaPorId(int idConstancia) {
        ConstanciaRevision constanciaAlmacenada = buscarConstanciaPorId(idConstancia);
        return constanciaAlmacenada == null ? null : copiarConstancia(constanciaAlmacenada);
    }

    @Override
    public void validarConstancia(int idConstancia) {
        ConstanciaRevision constanciaAlmacenada = buscarConstanciaPorId(idConstancia);
        if (constanciaAlmacenada != null) {
            constanciaAlmacenada.establecerEstado(EstadoValidacionConstancia.VALIDADA);
        }
    }

    private ConstanciaRevision buscarConstanciaPorId(int idConstancia) {
        for (ConstanciaRevision constanciaAlmacenada : CONSTANCIAS_ALMACENADAS) {
            if (constanciaAlmacenada.obtenerIdConstancia() == idConstancia) {
                return constanciaAlmacenada;
            }
        }
        return null;
    }

    // Se guardan y entregan copias para que cambios fuera del DAO no alteren el almacen
    private static ConstanciaRevision copiarConstancia(ConstanciaRevision constancia) {
        return new ConstanciaRevision(constancia.obtenerIdConstancia(),
                constancia.obtenerFolio(), constancia.obtenerNombreEstudiante(),
                constancia.obtenerNombreCurso(), constancia.obtenerPeriodo(),
                constancia.obtenerFechaEmision(), constancia.obtenerEstado());
    }
}
