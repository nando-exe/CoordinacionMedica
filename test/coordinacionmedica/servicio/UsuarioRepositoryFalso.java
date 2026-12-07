package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IUsuarioRepository;
import coordinacionmedica.servicio.pojo.Usuario;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio falso para las pruebas: simula los nombres de usuario
 * que ya existen en la base de datos.
 *
 * @author andre
 */
public class UsuarioRepositoryFalso implements IUsuarioRepository {
    private final List<String> nombresExistentes = new ArrayList<>();

    public void agregarNombreUsuario(String nombreUsuario) {
        nombresExistentes.add(nombreUsuario);
    }

    @Override
    public Optional<Usuario> obtenerPorCredenciales(String nombreUsuario, String contraseniaCifrada) {
        return Optional.empty();
    }

    @Override
    public List<String> obtenerNombresUsuarioSimilares(String base) {
        List<String> similares = new ArrayList<>();
        for (String nombre : nombresExistentes) {
            if (nombre.startsWith(base)) {
                similares.add(nombre);
            }
        }
        return similares;
    }

    @Override
    public Optional<String> obtenerNombreUsuario(int idUsuario) {
        return Optional.empty();
    }
}
