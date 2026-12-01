package coordinacionmedica.servicio.pojo;

import coordinacionmedica.servicio.pojo.enumeraciones.RolPersonal;

/**
 * Integrante del personal (Coordinadora, Administrativo o Tutor) con su cuenta de acceso.
 *
 * @author Lily Reyes Javier Yajseel
 */
public class IntegrantePersonal {

    public static final int LONGITUD_MAXIMA_NOMBRE = 60;
    public static final int LONGITUD_MAXIMA_APELLIDO = 60;
    public static final int LONGITUD_MAXIMA_CORREO = 100;
    public static final int LONGITUD_MAXIMA_ESPECIALIDAD = 80;

    private int idPersonal;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String correo;
    private RolPersonal rol;
    private String especialidad;
    private String nombreUsuario;
    private String contrasenaCifrada;
    private boolean estaActivo;
    private boolean credencialesEnviadas;
    /* Solo vive en memoria para poder reenviarla (FA04); nunca se guarda en el repositorio */
    private String contrasenaTemporal;

    public int obtenerIdPersonal() {
        return idPersonal;
    }

    public void establecerIdPersonal(int idPersonal) {
        this.idPersonal = idPersonal;
    }

    public String obtenerNombre() {
        return nombre;
    }

    public void establecerNombre(String nombre) {
        this.nombre = nombre;
    }

    public String obtenerApellidoPaterno() {
        return apellidoPaterno;
    }

    public void establecerApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String obtenerApellidoMaterno() {
        return apellidoMaterno;
    }

    public void establecerApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public String obtenerCorreo() {
        return correo;
    }

    public void establecerCorreo(String correo) {
        this.correo = correo;
    }

    public RolPersonal obtenerRol() {
        return rol;
    }

    public void establecerRol(RolPersonal rol) {
        this.rol = rol;
    }

    public String obtenerEspecialidad() {
        return especialidad;
    }

    public void establecerEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String obtenerNombreUsuario() {
        return nombreUsuario;
    }

    public void establecerNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String obtenerContrasenaCifrada() {
        return contrasenaCifrada;
    }

    public void establecerContrasenaCifrada(String contrasenaCifrada) {
        this.contrasenaCifrada = contrasenaCifrada;
    }

    public boolean obtenerEstaActivo() {
        return estaActivo;
    }

    public void establecerEstaActivo(boolean estaActivo) {
        this.estaActivo = estaActivo;
    }

    public boolean obtenerCredencialesEnviadas() {
        return credencialesEnviadas;
    }

    public void establecerCredencialesEnviadas(boolean credencialesEnviadas) {
        this.credencialesEnviadas = credencialesEnviadas;
    }

    public String obtenerContrasenaTemporal() {
        return contrasenaTemporal;
    }

    public void establecerContrasenaTemporal(String contrasenaTemporal) {
        this.contrasenaTemporal = contrasenaTemporal;
    }
}
