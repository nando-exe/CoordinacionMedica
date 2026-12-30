package coordinacionmedica.modelo.correo;

import coordinacionmedica.servicio.interfaz.ICorreoServicio;

/**
 * @author yajseel
 */
public class CorreoSimulado implements ICorreoServicio {

    @Override
    public void enviarCredenciales(String correo, String nombreUsuario,
            String contrasenaGenerada) {
        System.out.println("[CorreoSimulado] Para: " + correo + " | Usuario: " + nombreUsuario +
                " | Contraseña: " + contrasenaGenerada);
    }
}
