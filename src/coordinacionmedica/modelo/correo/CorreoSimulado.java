package coordinacionmedica.modelo.correo;

import coordinacionmedica.servicio.interfaz.ICorreoService;

/**
 * Sustituto del envio real de correos: solo imprime el mensaje en la consola de NetBeans.
 * Cuando exista el servidor de correo se cambia por una clase que implemente ICorreoService.
 *
 * @author Lily Reyes Javier Yajseel
 */
public class CorreoSimulado implements ICorreoService {

    @Override
    public void enviarCredenciales(String correo, String nombreUsuario,
            String contrasenaTemporal) {
        System.out.println("[CorreoSimulado] Para: " + correo + " | Usuario: " + nombreUsuario
                + " | Contraseña temporal: " + contrasenaTemporal);
    }
}
