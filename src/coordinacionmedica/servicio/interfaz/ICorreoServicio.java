package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.excepcion.EnvioCorreoExcepcion;

/**
 * @author yajseel
 */
public interface ICorreoServicio {

    public void enviarCredenciales(String correo, String nombreUsuario,
            String contrasenaTemporal) throws EnvioCorreoExcepcion;
}
