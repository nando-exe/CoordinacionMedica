package coordinacionmedica.servicio;

import coordinacionmedica.servicio.excepcion.EnvioCorreoException;
import coordinacionmedica.servicio.interfaz.ICorreoService;
import coordinacionmedica.servicio.interfaz.IPersonalRepository;
import coordinacionmedica.servicio.interfaz.IPersonalSesionRepository;
import coordinacionmedica.servicio.pojo.IntegrantePersonal;
import coordinacionmedica.servicio.pojo.Personal;
import coordinacionmedica.servicio.pojo.enumeraciones.CampoPersonal;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoBajaPersonal;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoEnvioCredenciales;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoModificacionPersonal;
import coordinacionmedica.servicio.pojo.enumeraciones.ResultadoRegistroPersonal;
import coordinacionmedica.servicio.pojo.enumeraciones.RolPersonal;
import coordinacionmedica.utilidades.Utilidades;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Reglas de negocio del personal.
 *
 * @author Lily Reyes Javier Yajseel
 */
public class PersonalService {

    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final String CARACTERES_CONTRASENA =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final int LONGITUD_CONTRASENA_TEMPORAL = 10;

    private final IPersonalRepository personalRepository;
    private final ICorreoService correoService;
    private final IPersonalSesionRepository personalSesionRepository;
    private final SecureRandom generadorAleatorio = new SecureRandom();

    public PersonalService(IPersonalSesionRepository personalSesionRepository) {
        this.personalRepository = null;
        this.correoService = null;
        this.personalSesionRepository = personalSesionRepository;
    }

    public PersonalService(IPersonalRepository personalRepository,
            ICorreoService correoService) {
        this.personalRepository = personalRepository;
        this.correoService = correoService;
        this.personalSesionRepository = null;
    }

    public Optional<Personal> obtenerPorIdPersona(int idPersona) throws SQLException {
        if (personalSesionRepository == null) {
            throw new IllegalStateException("Repositorio de sesion de personal no configurado");
        }
        return personalSesionRepository.obtenerPorIdPersona(idPersona);
    }

    /**
     * Apellido materno es opcional; la especialidad solo es obligatoria para el Tutor.
     */
    public List<CampoPersonal> obtenerCamposIncompletos(IntegrantePersonal personal) {
        List<CampoPersonal> camposIncompletos = new ArrayList<>();
        if (verificarSiEstaVacio(personal.obtenerNombre())) {
            camposIncompletos.add(CampoPersonal.NOMBRE);
        }
        if (verificarSiEstaVacio(personal.obtenerApellidoPaterno())) {
            camposIncompletos.add(CampoPersonal.APELLIDO_PATERNO);
        }
        if (verificarSiEstaVacio(personal.obtenerCorreo())) {
            camposIncompletos.add(CampoPersonal.CORREO);
        }
        if (personal.obtenerRol() == null) {
            camposIncompletos.add(CampoPersonal.ROL);
        } else if (personal.obtenerRol() == RolPersonal.TUTOR
                && verificarSiEstaVacio(personal.obtenerEspecialidad())) {
            camposIncompletos.add(CampoPersonal.ESPECIALIDAD);
        }
        return camposIncompletos;
    }

    public boolean verificarSiElCorreoEsValido(String correo) {
        return correo != null && PATRON_CORREO.matcher(correo.trim()).matches();
    }

    /**
     * Registra al integrante con su cuenta activa y envia sus credenciales. Si el correo
     * falla, la cuenta queda creada y el resultado es REGISTRADO_CON_ENVIO_PENDIENTE (EX03).
     */
    public ResultadoRegistroPersonal registrarPersonal(IntegrantePersonal personal)
            throws SQLException {
        if (!obtenerCamposIncompletos(personal).isEmpty()) {
            return ResultadoRegistroPersonal.CAMPOS_INCOMPLETOS;
        }
        eliminarEspaciosSobrantes(personal);
        if (!verificarSiElCorreoEsValido(personal.obtenerCorreo())) {
            return ResultadoRegistroPersonal.CORREO_INVALIDO;
        }
        if (personalRepository.verificarSiExisteCorreo(personal.obtenerCorreo())) {
            return ResultadoRegistroPersonal.CORREO_DUPLICADO;
        }
        generarCredenciales(personal);
        personal.establecerEstaActivo(true);
        personal.establecerCredencialesEnviadas(false);
        personalRepository.guardarPersonal(personal);
        ResultadoEnvioCredenciales envio = reenviarCredenciales(personal);
        if (envio == ResultadoEnvioCredenciales.ENVIO_FALLIDO) {
            return ResultadoRegistroPersonal.REGISTRADO_CON_ENVIO_PENDIENTE;
        }
        return ResultadoRegistroPersonal.REGISTRADO;
    }

    /**
     * Envia las credenciales de una cuenta ya registrada. Se usa tambien para FA04.
     */
    public ResultadoEnvioCredenciales reenviarCredenciales(IntegrantePersonal personal)
            throws SQLException {
        try {
            correoService.enviarCredenciales(personal.obtenerCorreo(),
                    personal.obtenerNombreUsuario(), personal.obtenerContrasenaTemporal());
        } catch (EnvioCorreoException excepcion) {
            return ResultadoEnvioCredenciales.ENVIO_FALLIDO;
        }
        personalRepository.marcarCredencialesComoEnviadas(personal.obtenerIdPersonal());
        personal.establecerCredencialesEnviadas(true);
        return ResultadoEnvioCredenciales.ENVIADAS;
    }

    public List<IntegrantePersonal> obtenerPersonalActivo() throws SQLException {
        return personalRepository.obtenerPersonalActivo();
    }

    /**
     * Modifica a un integrante. Revisa campos completos, formato y unicidad del correo (contra
     * cualquier otra cuenta, activa o inactiva) y que un Tutor con estudiantes activos no
     * cambie de rol.
     */
    public ResultadoModificacionPersonal modificarPersonal(IntegrantePersonal original,
            IntegrantePersonal modificado) throws SQLException {
        if (!obtenerCamposIncompletos(modificado).isEmpty()) {
            return ResultadoModificacionPersonal.CAMPOS_INCOMPLETOS;
        }
        eliminarEspaciosSobrantes(modificado);
        if (!verificarSiElCorreoEsValido(modificado.obtenerCorreo())) {
            return ResultadoModificacionPersonal.CORREO_INVALIDO;
        }
        if (personalRepository.verificarSiExisteCorreoEnOtraCuenta(
                modificado.obtenerCorreo(), modificado.obtenerIdPersonal())) {
            return ResultadoModificacionPersonal.CORREO_DUPLICADO;
        }
        boolean dejaDeSerTutor = original.obtenerRol() == RolPersonal.TUTOR
                && modificado.obtenerRol() != RolPersonal.TUTOR;
        if (dejaDeSerTutor && personalRepository.contarEstudiantesActivosAsignados(
                original.obtenerIdPersonal()) > 0) {
            return ResultadoModificacionPersonal.TUTOR_CON_ESTUDIANTES;
        }
        personalRepository.actualizarPersonal(modificado);
        return ResultadoModificacionPersonal.MODIFICADO;
    }

    /**
     * Da de baja a un integrante. Revisa, en este orden: que siga activo, que no sea la cuenta
     * en sesion y que, si es Tutor, no tenga estudiantes activos.
     */
    public ResultadoBajaPersonal darDeBajaPersonal(int idPersonal, String nombreUsuarioEnSesion)
            throws SQLException {
        IntegrantePersonal personal = personalRepository.obtenerPersonalPorId(idPersonal);
        if (personal == null || !personal.obtenerEstaActivo()) {
            return ResultadoBajaPersonal.PERSONAL_NO_DISPONIBLE;
        }
        if (personal.obtenerNombreUsuario().equalsIgnoreCase(nombreUsuarioEnSesion)) {
            return ResultadoBajaPersonal.CUENTA_PROPIA;
        }
        if (personal.obtenerRol() == RolPersonal.TUTOR
                && personalRepository.contarEstudiantesActivosAsignados(idPersonal) > 0) {
            return ResultadoBajaPersonal.TUTOR_CON_ESTUDIANTES;
        }
        personalRepository.darDeBajaPersonal(idPersonal);
        return ResultadoBajaPersonal.DADO_DE_BAJA;
    }

    private void generarCredenciales(IntegrantePersonal personal) throws SQLException {
        personal.establecerNombreUsuario(generarNombreUsuarioDisponible(personal));
        String contrasenaTemporal = generarContrasenaTemporal();
        personal.establecerContrasenaTemporal(contrasenaTemporal);
        personal.establecerContrasenaCifrada(
                Utilidades.generarCifradoSHA256(contrasenaTemporal));
    }

    /* Primera letra del nombre + apellido paterno, en minusculas y sin acentos; si ya existe
       se agrega un numero consecutivo */
    private String generarNombreUsuarioDisponible(IntegrantePersonal personal) throws SQLException {
        String base = quitarAcentosYEspacios(personal.obtenerNombre().substring(0, 1)
                + personal.obtenerApellidoPaterno()).toLowerCase();
        String nombreUsuario = base;
        int consecutivo = 1;
        while (personalRepository.verificarSiExisteNombreUsuario(nombreUsuario)) {
            consecutivo++;
            nombreUsuario = base + consecutivo;
        }
        return nombreUsuario;
    }

    private String quitarAcentosYEspacios(String texto) {
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinAcentos.replaceAll("[^A-Za-z0-9]", "");
    }

    private String generarContrasenaTemporal() {
        StringBuilder contrasena = new StringBuilder();
        for (int indice = 0; indice < LONGITUD_CONTRASENA_TEMPORAL; indice++) {
            contrasena.append(CARACTERES_CONTRASENA.charAt(
                    generadorAleatorio.nextInt(CARACTERES_CONTRASENA.length())));
        }
        return contrasena.toString();
    }

    private boolean verificarSiEstaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private void eliminarEspaciosSobrantes(IntegrantePersonal personal) {
        personal.establecerNombre(personal.obtenerNombre().trim());
        personal.establecerApellidoPaterno(personal.obtenerApellidoPaterno().trim());
        personal.establecerApellidoMaterno(verificarSiEstaVacio(personal.obtenerApellidoMaterno())
                ? "" : personal.obtenerApellidoMaterno().trim());
        personal.establecerCorreo(personal.obtenerCorreo().trim());
        if (personal.obtenerRol() == RolPersonal.TUTOR) {
            personal.establecerEspecialidad(personal.obtenerEspecialidad().trim());
        } else {
            personal.establecerEspecialidad("");
        }
    }
}
