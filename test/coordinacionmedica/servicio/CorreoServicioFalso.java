package coordinacionmedica.servicio;

import coordinacionmedica.servicio.excepcion.EnvioCorreoExcepcion;
import coordinacionmedica.servicio.interfaz.ICorreoServicio;

/**
 * @author yajseel
 */
public class CorreoServicioFalso implements ICorreoServicio {

    private boolean debeFallarElEnvio = false;
    private int numeroDeEnvios = 0;
    private String ultimaContrasenaEnviada;

    /* Sección: control del repositorio falso desde las pruebas */
    public void establecerDebeFallarElEnvio(boolean debeFallarElEnvio) {
        this.debeFallarElEnvio = debeFallarElEnvio;
    }

    public int obtenerNumeroDeEnvios() {
        return numeroDeEnvios;
    }

    public String obtenerUltimaContrasenaEnviada() {
        return ultimaContrasenaEnviada;
    }

    /* Sección: implementación en memoria del repositorio */
    @Override
    public void enviarCredenciales(String correo, String nombreUsuario,
            String contrasenaTemporal) throws EnvioCorreoExcepcion {
        if (debeFallarElEnvio) {
            throw new EnvioCorreoExcepcion("Envio de correo simulado fallido", null);
        }
        numeroDeEnvios++;
        ultimaContrasenaEnviada = contrasenaTemporal;
    }
}
