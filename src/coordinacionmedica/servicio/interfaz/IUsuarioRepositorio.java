package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.Usuario;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * @author andre
 */
public interface IUsuarioRepositorio {

    /* Sección: inicio de sesión y nombres de usuario */
    public Optional<Usuario> obtenerPorCredenciales(String nombreUsuario,
            String contraseniaCifrada) throws SQLException;

    // Trae tambien los que llevan numero (jperez2, jperez3...) para elegir el siguiente libre
    public List<String> obtenerNombresUsuarioSimilares(String base) throws SQLException;

    public Optional<String> obtenerNombreUsuario(int idUsuario) throws SQLException;
}
