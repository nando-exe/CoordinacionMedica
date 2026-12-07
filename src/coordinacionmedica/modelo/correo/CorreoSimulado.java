package coordinacionmedica.modelo.correo;

import coordinacionmedica.servicio.interfaz.ICorreoServicio;

/**
 * @author yajseel
 */
public class CorreoSimulado implements ICorreoServicio {

    /* Sección: envío simulado de credenciales */
    @Override
    public void enviarCredenciales(String correo, String nombreUsuario,
            String contrasenaTemporal) {
        System.out.println("[CorreoSimulado] Para: " + correo + " | Usuario: " + nombreUsuario +
                " | Contraseña temporal: " + contrasenaTemporal);
    }
}
