package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.IntegrantePersonal;
import coordinacionmedica.servicio.entidad.enumeracion.CampoPersonal;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoBajaPersonal;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoEnvioCredenciales;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoModificacionPersonal;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroPersonal;
import coordinacionmedica.servicio.entidad.enumeracion.RolPersonal;
import coordinacionmedica.utilidad.Cifrador;
import java.sql.SQLException;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * @author yajseel
 */
public class PersonalServicioTest {

    private static final String CORREO = "jperez@hospital.mx";
    private static final String USUARIO_EN_SESION = "coordinadora";

    private PersonalRepositorioFalso personalRepositorio;
    private CorreoServicioFalso correoServicio;
    private PersonalServicio personalServicio;

    /* Sección: preparación de cada prueba */
    // Cada prueba empieza sin personal registrado y con el correo funcionando
    @Before
    public void prepararPrueba() {
        personalRepositorio = new PersonalRepositorioFalso();
        correoServicio = new CorreoServicioFalso();
        personalServicio = new PersonalServicio(personalRepositorio, correoServicio);
    }

    /* Sección: datos de ejemplo para las pruebas */
    private IntegrantePersonal crearIntegrante(String nombre, String apellidoPaterno,
            String correo, RolPersonal rol) {
        IntegrantePersonal integrante = new IntegrantePersonal();
        integrante.establecerNombre(nombre);
        integrante.establecerApellidoPaterno(apellidoPaterno);
        integrante.establecerApellidoMaterno("");
        integrante.establecerCorreo(correo);
        integrante.establecerRol(rol);
        integrante.establecerEspecialidad("");
        return integrante;
    }

    private IntegrantePersonal registrarTutor(String correo) throws SQLException {
        IntegrantePersonal tutor = crearIntegrante("Laura", "Gomez", correo, RolPersonal.TUTOR);
        tutor.establecerEspecialidad("Pediatria");
        personalServicio.registrarPersonal(tutor);
        return tutor;
    }

    private IntegrantePersonal copiarIntegrante(IntegrantePersonal integrante) {
        IntegrantePersonal copia = crearIntegrante(integrante.obtenerNombre(),
                integrante.obtenerApellidoPaterno(), integrante.obtenerCorreo(),
                integrante.obtenerRol());
        copia.establecerIdPersonal(integrante.obtenerIdPersonal());
        copia.establecerEspecialidad(integrante.obtenerEspecialidad());
        copia.establecerNombreUsuario(integrante.obtenerNombreUsuario());
        copia.establecerEstaActivo(integrante.obtenerEstaActivo());
        return copia;
    }

    /* Sección: CU-19 Registrar personal */

    @Test
    public void registrarPersonalCompletoLoGuardaActivoYEnviaCredenciales() throws SQLException {
        IntegrantePersonal integrante = crearIntegrante("Juan", "Perez", CORREO,
                RolPersonal.ADMINISTRATIVO);

        ResultadoRegistroPersonal resultado = personalServicio.registrarPersonal(integrante);

        assertEquals(ResultadoRegistroPersonal.REGISTRADO, resultado);
        assertTrue(integrante.obtenerEstaActivo());
        assertTrue(integrante.obtenerCredencialesEnviadas());
        assertEquals(1, correoServicio.obtenerNumeroDeEnvios());
    }

    @Test
    public void registrarPersonalGeneraNombreUsuarioSinAcentos() throws SQLException {
        IntegrantePersonal integrante = crearIntegrante("José", "Pérez", CORREO,
                RolPersonal.ADMINISTRATIVO);

        personalServicio.registrarPersonal(integrante);

        assertEquals("jperez", integrante.obtenerNombreUsuario());
    }

    @Test
    public void registrarPersonalConNombreUsuarioOcupadoAgregaConsecutivo() throws SQLException {
        personalServicio.registrarPersonal(crearIntegrante("Juan", "Perez", CORREO,
                RolPersonal.ADMINISTRATIVO));
        IntegrantePersonal integrante = crearIntegrante("Jorge", "Perez", "jorge@hospital.mx",
                RolPersonal.ADMINISTRATIVO);

        personalServicio.registrarPersonal(integrante);

        assertEquals("jperez2", integrante.obtenerNombreUsuario());
    }

    @Test
    public void registrarPersonalGuardaSoloElCifradoDeLaContrasena() throws SQLException {
        IntegrantePersonal integrante = crearIntegrante("Juan", "Perez", CORREO,
                RolPersonal.ADMINISTRATIVO);

        personalServicio.registrarPersonal(integrante);

        String contrasenaEnviada = correoServicio.obtenerUltimaContrasenaEnviada();
        assertNotEquals(contrasenaEnviada, integrante.obtenerContrasenaCifrada());
        assertEquals(Cifrador.generarCifradoSHA256(contrasenaEnviada),
                integrante.obtenerContrasenaCifrada());
    }

    @Test
    public void registrarPersonalConCorreoRegistradoRegresaDuplicado() throws SQLException {
        personalServicio.registrarPersonal(crearIntegrante("Juan", "Perez", CORREO,
                RolPersonal.ADMINISTRATIVO));

        ResultadoRegistroPersonal resultado = personalServicio.registrarPersonal(
                crearIntegrante("Ana", "Lopez", CORREO.toUpperCase(),
                RolPersonal.ADMINISTRATIVO));

        assertEquals(ResultadoRegistroPersonal.CORREO_DUPLICADO, resultado);
        assertEquals(1, personalRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void registrarPersonalConCorreoMalFormadoRegresaInvalido() throws SQLException {
        ResultadoRegistroPersonal resultado = personalServicio.registrarPersonal(
                crearIntegrante("Juan", "Perez", "jperez@hospital", RolPersonal.ADMINISTRATIVO));

        assertEquals(ResultadoRegistroPersonal.CORREO_INVALIDO, resultado);
    }

    @Test
    public void registrarPersonalSinDatosRegresaCamposIncompletos() throws SQLException {
        ResultadoRegistroPersonal resultado = personalServicio.registrarPersonal(
                crearIntegrante("", " ", "", null));

        assertEquals(ResultadoRegistroPersonal.CAMPOS_INCOMPLETOS, resultado);
        assertEquals(0, personalRepositorio.obtenerNumeroDeEscrituras());
    }

    @Test
    public void registrarTutorSinEspecialidadLoRegistra() throws SQLException {
        IntegrantePersonal tutor = crearIntegrante("Laura", "Gomez", CORREO, RolPersonal.TUTOR);

        List<CampoPersonal> camposIncompletos = personalServicio.obtenerCamposIncompletos(tutor);
        ResultadoRegistroPersonal resultado = personalServicio.registrarPersonal(tutor);

        assertTrue(camposIncompletos.isEmpty());
        assertEquals(ResultadoRegistroPersonal.REGISTRADO, resultado);
    }

    @Test
    public void registrarPersonalConFallaDeCorreoConservaLaCuentaActiva() throws SQLException {
        correoServicio.establecerDebeFallarElEnvio(true);
        IntegrantePersonal integrante = crearIntegrante("Juan", "Perez", CORREO,
                RolPersonal.ADMINISTRATIVO);

        ResultadoRegistroPersonal resultado = personalServicio.registrarPersonal(integrante);

        assertEquals(ResultadoRegistroPersonal.REGISTRADO_CON_ENVIO_PENDIENTE, resultado);
        assertTrue(integrante.obtenerEstaActivo());
        assertFalse(integrante.obtenerCredencialesEnviadas());
    }

    @Test
    public void reenviarCredencialesDespuesDeUnaFallaLasMarcaEnviadas() throws SQLException {
        correoServicio.establecerDebeFallarElEnvio(true);
        IntegrantePersonal integrante = crearIntegrante("Juan", "Perez", CORREO,
                RolPersonal.ADMINISTRATIVO);
        personalServicio.registrarPersonal(integrante);
        correoServicio.establecerDebeFallarElEnvio(false);

        ResultadoEnvioCredenciales resultado = personalServicio.reenviarCredenciales(integrante);

        assertEquals(ResultadoEnvioCredenciales.ENVIADAS, resultado);
        assertTrue(personalRepositorio.obtenerPersonalPorId(
                integrante.obtenerIdPersonal()).obtenerCredencialesEnviadas());
    }

    /* Sección: CU-20 Modificar personal */

    @Test
    public void modificarPersonalConSuMismoCorreoLoActualiza() throws SQLException {
        IntegrantePersonal original = crearIntegrante("Juan", "Perez", CORREO,
                RolPersonal.ADMINISTRATIVO);
        personalServicio.registrarPersonal(original);
        IntegrantePersonal modificado = copiarIntegrante(original);
        modificado.establecerApellidoPaterno("Perez Lara");

        ResultadoModificacionPersonal resultado = personalServicio.modificarPersonal(
                copiarIntegrante(original), modificado);

        assertEquals(ResultadoModificacionPersonal.MODIFICADO, resultado);
        assertEquals("Perez Lara", personalRepositorio.obtenerPersonalPorId(
                original.obtenerIdPersonal()).obtenerApellidoPaterno());
    }

    @Test
    public void modificarPersonalConCorreoDeOtroActivoRegresaDuplicado() throws SQLException {
        personalServicio.registrarPersonal(crearIntegrante("Juan", "Perez", CORREO,
                RolPersonal.ADMINISTRATIVO));
        IntegrantePersonal original = registrarTutor("lgomez@hospital.mx");
        IntegrantePersonal modificado = copiarIntegrante(original);
        modificado.establecerCorreo(CORREO);

        ResultadoModificacionPersonal resultado = personalServicio.modificarPersonal(
                copiarIntegrante(original), modificado);

        assertEquals(ResultadoModificacionPersonal.CORREO_DUPLICADO, resultado);
    }

    @Test
    public void modificarPersonalConCorreoDeCuentaInactivaNoEsDuplicado() throws SQLException {
        IntegrantePersonal anterior = crearIntegrante("Juan", "Perez", CORREO,
                RolPersonal.ADMINISTRATIVO);
        personalServicio.registrarPersonal(anterior);
        personalRepositorio.darDeBajaPersonal(anterior.obtenerIdPersonal());
        IntegrantePersonal original = registrarTutor("lgomez@hospital.mx");
        IntegrantePersonal modificado = copiarIntegrante(original);
        modificado.establecerCorreo(CORREO);

        ResultadoModificacionPersonal resultado = personalServicio.modificarPersonal(
                copiarIntegrante(original), modificado);

        assertEquals(ResultadoModificacionPersonal.MODIFICADO, resultado);
    }

    @Test
    public void modificarRolDeTutorConEstudiantesRegresaTutorConEstudiantes()
            throws SQLException {
        IntegrantePersonal original = registrarTutor("lgomez@hospital.mx");
        personalRepositorio.asignarEstudiantesActivos(original.obtenerIdPersonal(), 2);
        IntegrantePersonal modificado = copiarIntegrante(original);
        modificado.establecerRol(RolPersonal.ADMINISTRATIVO);

        ResultadoModificacionPersonal resultado = personalServicio.modificarPersonal(
                copiarIntegrante(original), modificado);

        assertEquals(ResultadoModificacionPersonal.TUTOR_CON_ESTUDIANTES, resultado);
        assertEquals(RolPersonal.TUTOR, personalRepositorio.obtenerPersonalPorId(
                original.obtenerIdPersonal()).obtenerRol());
    }

    /* Sección: CU-20 Dar de baja personal */

    @Test
    public void darDeBajaPersonalActivoLoDejaInactivo() throws SQLException {
        IntegrantePersonal integrante = crearIntegrante("Juan", "Perez", CORREO,
                RolPersonal.ADMINISTRATIVO);
        personalServicio.registrarPersonal(integrante);

        ResultadoBajaPersonal resultado = personalServicio.darDeBajaPersonal(
                integrante.obtenerIdPersonal(), USUARIO_EN_SESION);

        assertEquals(ResultadoBajaPersonal.DADO_DE_BAJA, resultado);
        assertTrue(personalServicio.obtenerPersonalActivo().isEmpty());
    }

    @Test
    public void darDeBajaLaCuentaEnSesionRegresaCuentaPropia() throws SQLException {
        IntegrantePersonal integrante = crearIntegrante("Juan", "Perez", CORREO,
                RolPersonal.COORDINADORA);
        personalServicio.registrarPersonal(integrante);

        ResultadoBajaPersonal resultado = personalServicio.darDeBajaPersonal(
                integrante.obtenerIdPersonal(), "JPEREZ");

        assertEquals(ResultadoBajaPersonal.CUENTA_PROPIA, resultado);
        assertTrue(integrante.obtenerEstaActivo());
    }

    @Test
    public void darDeBajaTutorConEstudiantesRegresaTutorConEstudiantes() throws SQLException {
        IntegrantePersonal tutor = registrarTutor("lgomez@hospital.mx");
        personalRepositorio.asignarEstudiantesActivos(tutor.obtenerIdPersonal(), 1);

        ResultadoBajaPersonal resultado = personalServicio.darDeBajaPersonal(
                tutor.obtenerIdPersonal(), USUARIO_EN_SESION);

        assertEquals(ResultadoBajaPersonal.TUTOR_CON_ESTUDIANTES, resultado);
        assertTrue(tutor.obtenerEstaActivo());
    }

    @Test
    public void darDeBajaPersonalYaInactivoRegresaNoDisponible() throws SQLException {
        IntegrantePersonal integrante = crearIntegrante("Juan", "Perez", CORREO,
                RolPersonal.ADMINISTRATIVO);
        personalServicio.registrarPersonal(integrante);
        personalServicio.darDeBajaPersonal(integrante.obtenerIdPersonal(), USUARIO_EN_SESION);

        ResultadoBajaPersonal resultado = personalServicio.darDeBajaPersonal(
                integrante.obtenerIdPersonal(), USUARIO_EN_SESION);

        assertEquals(ResultadoBajaPersonal.PERSONAL_NO_DISPONIBLE, resultado);
    }
}
