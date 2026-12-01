package coordinacionmedica.modelo.dao;

import coordinacionmedica.servicio.interfaz.IGestionPersonalRepository;
import coordinacionmedica.servicio.pojo.IntegrantePersonal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Almacen en memoria de personal, para usar mientras no exista la base de datos.
 * Cuando exista, se reemplaza por un PersonalDAO con JDBC que implemente la misma interfaz.
 *
 * @author Lily Reyes Javier Yajseel
 */
public class GestionPersonalMemoriaDAO implements IGestionPersonalRepository {

    /* El almacen es estatico para que lo compartan las pantallas de CU-19 y CU-20 */
    private static final List<IntegrantePersonal> PERSONAL_ALMACENADO = new ArrayList<>();
    private static int ultimoIdPersonal = 0;
    /* Mientras no exista el modulo de estudiantes, se pueden simular con este mapa */
    private static final Map<Integer, Integer> ESTUDIANTES_POR_TUTOR = new HashMap<>();

    public static void reiniciarAlmacen() {
        PERSONAL_ALMACENADO.clear();
        ultimoIdPersonal = 0;
        ESTUDIANTES_POR_TUTOR.clear();
    }

    public static void asignarEstudiantesActivos(int idTutor, int cantidad) {
        ESTUDIANTES_POR_TUTOR.put(idTutor, cantidad);
    }

    @Override
    public boolean verificarSiExisteCorreo(String correo) {
        for (IntegrantePersonal personalAlmacenado : PERSONAL_ALMACENADO) {
            if (personalAlmacenado.obtenerCorreo().equalsIgnoreCase(correo)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean verificarSiExisteNombreUsuario(String nombreUsuario) {
        for (IntegrantePersonal personalAlmacenado : PERSONAL_ALMACENADO) {
            if (personalAlmacenado.obtenerNombreUsuario().equalsIgnoreCase(nombreUsuario)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void guardarPersonal(IntegrantePersonal personal) {
        ultimoIdPersonal++;
        personal.establecerIdPersonal(ultimoIdPersonal);
        PERSONAL_ALMACENADO.add(copiarPersonal(personal));
    }

    @Override
    public void marcarCredencialesComoEnviadas(int idPersonal) {
        for (IntegrantePersonal personalAlmacenado : PERSONAL_ALMACENADO) {
            if (personalAlmacenado.obtenerIdPersonal() == idPersonal) {
                personalAlmacenado.establecerCredencialesEnviadas(true);
            }
        }
    }

    @Override
    public List<IntegrantePersonal> obtenerPersonalActivo() {
        List<IntegrantePersonal> personalActivo = new ArrayList<>();
        for (IntegrantePersonal personalAlmacenado : PERSONAL_ALMACENADO) {
            if (personalAlmacenado.obtenerEstaActivo()) {
                personalActivo.add(copiarPersonal(personalAlmacenado));
            }
        }
        return personalActivo;
    }

    @Override
    public IntegrantePersonal obtenerPersonalPorId(int idPersonal) {
        IntegrantePersonal personalAlmacenado = buscarPersonalPorId(idPersonal);
        return personalAlmacenado == null ? null : copiarPersonal(personalAlmacenado);
    }

    @Override
    public boolean verificarSiExisteCorreoEnOtraCuenta(String correo, int idPersonal) {
        for (IntegrantePersonal personalAlmacenado : PERSONAL_ALMACENADO) {
            if (personalAlmacenado.obtenerIdPersonal() != idPersonal
                    && personalAlmacenado.obtenerCorreo().equalsIgnoreCase(correo)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int contarEstudiantesActivosAsignados(int idTutor) {
        Integer cantidad = ESTUDIANTES_POR_TUTOR.get(idTutor);
        return cantidad == null ? 0 : cantidad;
    }

    @Override
    public void actualizarPersonal(IntegrantePersonal personal) {
        IntegrantePersonal personalAlmacenado = buscarPersonalPorId(personal.obtenerIdPersonal());
        if (personalAlmacenado != null) {
            personalAlmacenado.establecerNombre(personal.obtenerNombre());
            personalAlmacenado.establecerApellidoPaterno(personal.obtenerApellidoPaterno());
            personalAlmacenado.establecerApellidoMaterno(personal.obtenerApellidoMaterno());
            personalAlmacenado.establecerCorreo(personal.obtenerCorreo());
            personalAlmacenado.establecerRol(personal.obtenerRol());
            personalAlmacenado.establecerEspecialidad(personal.obtenerEspecialidad());
        }
    }

    @Override
    public void darDeBajaPersonal(int idPersonal) {
        IntegrantePersonal personalAlmacenado = buscarPersonalPorId(idPersonal);
        if (personalAlmacenado != null) {
            personalAlmacenado.establecerEstaActivo(false);
        }
    }

    private IntegrantePersonal buscarPersonalPorId(int idPersonal) {
        for (IntegrantePersonal personalAlmacenado : PERSONAL_ALMACENADO) {
            if (personalAlmacenado.obtenerIdPersonal() == idPersonal) {
                return personalAlmacenado;
            }
        }
        return null;
    }

    // Se guardan y entregan copias sin la contrasena temporal, que nunca se persiste
    private IntegrantePersonal copiarPersonal(IntegrantePersonal personal) {
        IntegrantePersonal copia = new IntegrantePersonal();
        copia.establecerIdPersonal(personal.obtenerIdPersonal());
        copia.establecerNombre(personal.obtenerNombre());
        copia.establecerApellidoPaterno(personal.obtenerApellidoPaterno());
        copia.establecerApellidoMaterno(personal.obtenerApellidoMaterno());
        copia.establecerCorreo(personal.obtenerCorreo());
        copia.establecerRol(personal.obtenerRol());
        copia.establecerEspecialidad(personal.obtenerEspecialidad());
        copia.establecerNombreUsuario(personal.obtenerNombreUsuario());
        copia.establecerContrasenaCifrada(personal.obtenerContrasenaCifrada());
        copia.establecerEstaActivo(personal.obtenerEstaActivo());
        copia.establecerCredencialesEnviadas(personal.obtenerCredencialesEnviadas());
        return copia;
    }
}
