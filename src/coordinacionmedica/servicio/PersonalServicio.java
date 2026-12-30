package coordinacionmedica.servicio;

import coordinacionmedica.servicio.excepcion.EnvioCorreoExcepcion;
import coordinacionmedica.servicio.interfaz.ICorreoServicio;
import coordinacionmedica.servicio.interfaz.IPersonalRepositorio;
import coordinacionmedica.servicio.interfaz.IPersonalSesionRepositorio;
import coordinacionmedica.servicio.entidad.IntegrantePersonal;
import coordinacionmedica.servicio.entidad.Personal;
import coordinacionmedica.servicio.entidad.enumeracion.CampoPersonal;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoBajaPersonal;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoEnvioCredenciales;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoModificacionPersonal;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroPersonal;
import coordinacionmedica.servicio.entidad.enumeracion.RolPersonal;
import coordinacionmedica.utilidad.Cifrador;
import coordinacionmedica.utilidad.GeneradorNombreUsuario;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * @author yajseel
 */
public class PersonalServicio {

    private static final Pattern PATRON_NOMBRE = Pattern.compile("^\\p{L}+( \\p{L}+)*$");
    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final int LETRAS_POR_DATO = 3;
    private static final int CIFRAS_ALEATORIAS = 4;
    private static final int LIMITE_CIFRAS_ALEATORIAS = 10000;
    private static final String TEXTO_POR_DEFECTO = "Per";

    private final IPersonalRepositorio personalRepositorio;
    private final ICorreoServicio correoServicio;
    private final IPersonalSesionRepositorio personalSesionRepositorio;
    private final SecureRandom generadorAleatorio = new SecureRandom();

    public PersonalServicio(IPersonalSesionRepositorio personalSesionRepositorio) {
        this.personalRepositorio = null;
        this.correoServicio = null;
        this.personalSesionRepositorio = personalSesionRepositorio;
    }

    public PersonalServicio(IPersonalRepositorio personalRepositorio,
            ICorreoServicio correoServicio) {
        this.personalRepositorio = personalRepositorio;
        this.correoServicio = correoServicio;
        this.personalSesionRepositorio = null;
    }

    public Optional<Personal> obtenerPorIdPersona(int idPersona) throws SQLException {
        if (personalSesionRepositorio == null) {
            throw new IllegalStateException("Repositorio de sesion de personal no configurado");
        }
        return personalSesionRepositorio.obtenerPorIdPersona(idPersona);
    }

    public List<CampoPersonal> obtenerCamposIncompletos(IntegrantePersonal personal) {
        List<CampoPersonal> camposIncompletos = new ArrayList<>();
        if (verificarSiEstaVacio(personal.obtenerNombre())) {
            camposIncompletos.add(CampoPersonal.NOMBRE);
        }
        if (verificarSiEstaVacio(personal.obtenerApellidoPaterno())) {
            camposIncompletos.add(CampoPersonal.APELLIDOS);
        }
        if (verificarSiEstaVacio(personal.obtenerCorreo())) {
            camposIncompletos.add(CampoPersonal.CORREO);
        }
        if (personal.obtenerRol() == null) {
            camposIncompletos.add(CampoPersonal.ROL);
        }
        return camposIncompletos;
    }

    public List<CampoPersonal> obtenerCamposConNombreInvalido(IntegrantePersonal personal) {
        List<CampoPersonal> camposInvalidos = new ArrayList<>();
        if (!verificarSiElNombreEsValido(personal.obtenerNombre())) {
            camposInvalidos.add(CampoPersonal.NOMBRE);
        }
        boolean apellidoMaternoEsValido = verificarSiEstaVacio(personal.obtenerApellidoMaterno())
                || verificarSiElNombreEsValido(personal.obtenerApellidoMaterno());
        if (!verificarSiElNombreEsValido(personal.obtenerApellidoPaterno()) ||
                !apellidoMaternoEsValido) {
            camposInvalidos.add(CampoPersonal.APELLIDOS);
        }
        return camposInvalidos;
    }

    public boolean verificarSiElNombreEsValido(String nombre) {
        return nombre != null && PATRON_NOMBRE.matcher(nombre.trim()).matches();
    }

    public boolean verificarSiElCorreoEsValido(String correo) {
        return correo != null && PATRON_CORREO.matcher(correo.trim()).matches();
    }

    public ResultadoRegistroPersonal registrarPersonal(IntegrantePersonal personal)
            throws SQLException {
        if (!obtenerCamposIncompletos(personal).isEmpty()) {
            return ResultadoRegistroPersonal.CAMPOS_INCOMPLETOS;
        }
        eliminarEspaciosSobrantes(personal);
        if (!obtenerCamposConNombreInvalido(personal).isEmpty()) {
            return ResultadoRegistroPersonal.NOMBRE_INVALIDO;
        }
        if (!verificarSiElCorreoEsValido(personal.obtenerCorreo())) {
            return ResultadoRegistroPersonal.CORREO_INVALIDO;
        }
        if (personalRepositorio.verificarSiExisteCorreo(personal.obtenerCorreo())) {
            return ResultadoRegistroPersonal.CORREO_DUPLICADO;
        }
        generarCredenciales(personal);
        personal.establecerEstaActivo(true);
        personal.establecerCredencialesEnviadas(false);
        personalRepositorio.guardarPersonal(personal);
        ResultadoEnvioCredenciales envio = reenviarCredenciales(personal);
        if (envio == ResultadoEnvioCredenciales.ENVIO_FALLIDO) {
            return ResultadoRegistroPersonal.REGISTRADO_CON_ENVIO_PENDIENTE;
        }
        return ResultadoRegistroPersonal.REGISTRADO;
    }

    public ResultadoEnvioCredenciales reenviarCredenciales(IntegrantePersonal personal)
            throws SQLException {
        try {
            correoServicio.enviarCredenciales(personal.obtenerCorreo(),
                    personal.obtenerNombreUsuario(), personal.obtenerContrasenaGenerada());
        } catch (EnvioCorreoExcepcion excepcion) {
            return ResultadoEnvioCredenciales.ENVIO_FALLIDO;
        }
        personalRepositorio.marcarCredencialesComoEnviadas(personal.obtenerIdPersonal());
        personal.establecerCredencialesEnviadas(true);
        return ResultadoEnvioCredenciales.ENVIADAS;
    }

    public List<IntegrantePersonal> obtenerPersonalActivo() throws SQLException {
        return personalRepositorio.obtenerPersonalActivo();
    }

    public ResultadoModificacionPersonal modificarPersonal(IntegrantePersonal original,
            IntegrantePersonal modificado) throws SQLException {
        if (!obtenerCamposIncompletos(modificado).isEmpty()) {
            return ResultadoModificacionPersonal.CAMPOS_INCOMPLETOS;
        }
        eliminarEspaciosSobrantes(modificado);
        if (!obtenerCamposConNombreInvalido(modificado).isEmpty()) {
            return ResultadoModificacionPersonal.NOMBRE_INVALIDO;
        }
        if (!verificarSiElCorreoEsValido(modificado.obtenerCorreo())) {
            return ResultadoModificacionPersonal.CORREO_INVALIDO;
        }
        boolean dejaDeSerTutor = original.obtenerRol() == RolPersonal.TUTOR &&
                modificado.obtenerRol() != RolPersonal.TUTOR;
        if (dejaDeSerTutor && personalRepositorio.contarEstudiantesActivosAsignados(
                original.obtenerIdPersonal()) > 0) {
            return ResultadoModificacionPersonal.TUTOR_CON_ESTUDIANTES;
        }
        if (personalRepositorio.verificarSiExisteCorreoEnOtroIntegranteActivo(
                modificado.obtenerCorreo(), modificado.obtenerIdPersonal())) {
            return ResultadoModificacionPersonal.CORREO_DUPLICADO;
        }
        personalRepositorio.actualizarPersonal(modificado);
        return ResultadoModificacionPersonal.MODIFICADO;
    }

    public ResultadoBajaPersonal darDeBajaPersonal(int idPersonal, String nombreUsuarioEnSesion)
            throws SQLException {
        IntegrantePersonal personal = personalRepositorio.obtenerPersonalPorId(idPersonal);
        if (personal == null || !personal.obtenerEstaActivo()) {
            return ResultadoBajaPersonal.PERSONAL_NO_DISPONIBLE;
        }
        if (personal.obtenerNombreUsuario().equalsIgnoreCase(nombreUsuarioEnSesion)) {
            return ResultadoBajaPersonal.CUENTA_PROPIA;
        }
        if (personal.obtenerRol() == RolPersonal.TUTOR &&
                personalRepositorio.contarEstudiantesActivosAsignados(idPersonal) > 0) {
            return ResultadoBajaPersonal.TUTOR_CON_ESTUDIANTES;
        }
        if (!personalRepositorio.darDeBajaPersonal(idPersonal)) {
            return ResultadoBajaPersonal.PERSONAL_NO_DISPONIBLE;
        }
        return ResultadoBajaPersonal.DADO_DE_BAJA;
    }

    private void generarCredenciales(IntegrantePersonal personal) throws SQLException {
        personal.establecerNombreUsuario(generarNombreUsuarioDisponible(personal));
        String contrasenaGenerada = generarContrasena(personal);
        personal.establecerContrasenaGenerada(contrasenaGenerada);
        personal.establecerContrasenaCifrada(
                Cifrador.generarCifradoSHA256(contrasenaGenerada));
    }

    private String generarNombreUsuarioDisponible(IntegrantePersonal personal) throws SQLException {
        String base = GeneradorNombreUsuario.generarBase(personal.obtenerNombre(),
                personal.obtenerApellidoPaterno(), personal.obtenerApellidoMaterno());
        String nombreUsuario = base;
        int consecutivo = 1;
        while (personalRepositorio.verificarSiExisteNombreUsuario(nombreUsuario)) {
            consecutivo++;
            nombreUsuario = base + consecutivo;
        }
        return nombreUsuario;
    }

    private String generarContrasena(IntegrantePersonal personal) {
        String parteDelNombre = tomarInicioCapitalizado(personal.obtenerNombre());
        String parteDelApellido = tomarInicioCapitalizado(personal.obtenerApellidoPaterno());
        String parteDeLetras = parteDelNombre + parteDelApellido;
        if (parteDeLetras.isEmpty()) {
            parteDeLetras = TEXTO_POR_DEFECTO;
        }
        String cifras = String.format("%0" + CIFRAS_ALEATORIAS + "d",
                generadorAleatorio.nextInt(LIMITE_CIFRAS_ALEATORIAS));
        return parteDeLetras + cifras;
    }

    private String tomarInicioCapitalizado(String texto) {
        if (texto == null) {
            return "";
        }
        String letras = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^A-Za-z]", "")
                .toLowerCase(Locale.ROOT);
        if (letras.isEmpty()) {
            return "";
        }
        String inicio = letras.substring(0, Math.min(LETRAS_POR_DATO, letras.length()));
        return inicio.substring(0, 1).toUpperCase(Locale.ROOT) + inicio.substring(1);
    }

    private boolean verificarSiEstaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private void eliminarEspaciosSobrantes(IntegrantePersonal personal) {
        personal.establecerNombre(personal.obtenerNombre().trim());
        personal.establecerApellidoPaterno(personal.obtenerApellidoPaterno().trim());
        personal.establecerApellidoMaterno(verificarSiEstaVacio(personal.obtenerApellidoMaterno()) ?
                "" : personal.obtenerApellidoMaterno().trim());
        personal.establecerCorreo(personal.obtenerCorreo().trim());
        boolean conservaEspecialidad = personal.obtenerRol() == RolPersonal.TUTOR &&
                !verificarSiEstaVacio(personal.obtenerEspecialidad());
        if (conservaEspecialidad) {
            personal.establecerEspecialidad(personal.obtenerEspecialidad().trim());
        } else {
            personal.establecerEspecialidad("");
        }
    }
}
