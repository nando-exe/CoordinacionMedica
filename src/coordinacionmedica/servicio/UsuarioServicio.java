package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IUsuarioRepositorio;
import coordinacionmedica.servicio.entidad.Usuario;
import coordinacionmedica.utilidad.Cifrador;
import java.sql.SQLException;
import java.util.Optional;

/**
 * @author andre
 */
public class UsuarioServicio {
    private final IUsuarioRepositorio usuarioRepositorio;

    public UsuarioServicio(IUsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    /* Sección: inicio de sesión y nombre de usuario */
    public Optional<Usuario> iniciarSesion(String nombreUsuario,
            String contrasenia) throws SQLException {
        String contraseniaCifrada = Cifrador.generarCifradoSHA256(contrasenia);
        return usuarioRepositorio.obtenerPorCredenciales(nombreUsuario, contraseniaCifrada);
    }

    public Optional<String> obtenerNombreUsuario(int idUsuario) throws SQLException {
        return usuarioRepositorio.obtenerNombreUsuario(idUsuario);
    }
}
