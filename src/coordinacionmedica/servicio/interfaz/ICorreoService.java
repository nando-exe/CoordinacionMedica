package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.excepcion.EnvioCorreoException;

/**
 * Envio de correos del sistema.
 *
 * @author Lily Reyes Javier Yajseel
 */
public interface ICorreoService {

    /**
     * Envia al correo indicado las credenciales de acceso de una cuenta nueva.
     *
     * @throws EnvioCorreoException si el correo no pudo enviarse (EX03)
     */
    public void enviarCredenciales(String correo, String nombreUsuario,
            String contrasenaTemporal) throws EnvioCorreoException;
}
