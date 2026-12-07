package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.excepcion.EnvioCorreoExcepcion;

/**
 * @author yajseel
 */
public interface ICorreoServicio {

    /* Sección: envío de credenciales */
    public void enviarCredenciales(String correo, String nombreUsuario,
            String contrasenaTemporal) throws EnvioCorreoExcepcion;
}
