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
import java.security.SecureRandom;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * @author yajseel
 */
public class PersonalServicio {

    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final String CARACTERES_CONTRASENA =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final int LONGITUD_CONTRASENA_TEMPORAL = 10;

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

    /* Sección: consulta del personal en sesión */
    public Optional<Personal> obtenerPorIdPersona(int idPersona) throws SQLException {
        if (personalSesionRepositorio == null) {
            throw new IllegalStateException("Repositorio de sesion de personal no configurado");
        }
        return personalSesionRepositorio.obtenerPorIdPersona(idPersona);
    }

    /* Sección: registro de personal */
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

    public boolean verificarSiElCorreoEsValido(String correo) {
        return correo != null && PATRON_CORREO.matcher(correo.trim()).matches();
    }

    public ResultadoRegistroPersonal registrarPersonal(IntegrantePersonal personal)
            throws SQLException {
        if (!obtenerCamposIncompletos(personal).isEmpty()) {
            return ResultadoRegistroPersonal.CAMPOS_INCOMPLETOS;
        }
        eliminarEspaciosSobrantes(personal);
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
        // Si el correo falla la cuenta no se revierte, para reenviar despues las
        // credenciales (EX03)
        ResultadoEnvioCredenciales envio = reenviarCredenciales(personal);
        if (envio == ResultadoEnvioCredenciales.ENVIO_FALLIDO) {
            return ResultadoRegistroPersonal.REGISTRADO_CON_ENVIO_PENDIENTE;
        }
        return ResultadoRegistroPersonal.REGISTRADO;
    }

    // Esta separado del registro porque tambien se usa para reenviar las credenciales (EX03)
    public ResultadoEnvioCredenciales reenviarCredenciales(IntegrantePersonal personal)
            throws SQLException {
        try {
            correoServicio.enviarCredenciales(personal.obtenerCorreo(),
                    personal.obtenerNombreUsuario(), personal.obtenerContrasenaTemporal());
        } catch (EnvioCorreoExcepcion excepcion) {
            return ResultadoEnvioCredenciales.ENVIO_FALLIDO;
        }
        personalRepositorio.marcarCredencialesComoEnviadas(personal.obtenerIdPersonal());
        personal.establecerCredencialesEnviadas(true);
        return ResultadoEnvioCredenciales.ENVIADAS;
    }

    /* Sección: consulta, modificación y baja de personal */
    public List<IntegrantePersonal> obtenerPersonalActivo() throws SQLException {
        return personalRepositorio.obtenerPersonalActivo();
    }

    public ResultadoModificacionPersonal modificarPersonal(IntegrantePersonal original,
            IntegrantePersonal modificado) throws SQLException {
        if (!obtenerCamposIncompletos(modificado).isEmpty()) {
            return ResultadoModificacionPersonal.CAMPOS_INCOMPLETOS;
        }
        eliminarEspaciosSobrantes(modificado);
        if (!verificarSiElCorreoEsValido(modificado.obtenerCorreo())) {
            return ResultadoModificacionPersonal.CORREO_INVALIDO;
        }
        /* Quitar el rol de Tutor a quien tiene estudiantes es un dato inválido del campo Rol,
           por eso se valida junto con los campos (FA03) antes de revisar el correo (FA02) */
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
        personalRepositorio.darDeBajaPersonal(idPersonal);
        return ResultadoBajaPersonal.DADO_DE_BAJA;
    }

    /* Sección: generación de credenciales */
    private void generarCredenciales(IntegrantePersonal personal) throws SQLException {
        personal.establecerNombreUsuario(generarNombreUsuarioDisponible(personal));
        String contrasenaTemporal = generarContrasenaTemporal();
        personal.establecerContrasenaTemporal(contrasenaTemporal);
        personal.establecerContrasenaCifrada(
                Cifrador.generarCifradoSHA256(contrasenaTemporal));
    }

    /* Primera letra del nombre + apellido paterno, en minusculas y sin acentos; si ya existe
       se agrega un numero consecutivo */
    private String generarNombreUsuarioDisponible(IntegrantePersonal personal) throws SQLException {
        String base = quitarAcentosYEspacios(personal.obtenerNombre().substring(0, 1) +
                personal.obtenerApellidoPaterno()).toLowerCase();
        String nombreUsuario = base;
        int consecutivo = 1;
        while (personalRepositorio.verificarSiExisteNombreUsuario(nombreUsuario)) {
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

    /* Sección: validaciones auxiliares */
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
