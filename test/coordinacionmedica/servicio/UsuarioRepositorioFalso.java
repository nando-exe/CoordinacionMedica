package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IUsuarioRepositorio;
import coordinacionmedica.servicio.entidad.Usuario;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author andre
 */
public class UsuarioRepositorioFalso implements IUsuarioRepositorio {
    private final List<String> nombresExistentes = new ArrayList<>();

    /* Sección: control del repositorio falso desde las pruebas */
    public void agregarNombreUsuario(String nombreUsuario) {
        nombresExistentes.add(nombreUsuario);
    }

    /* Sección: implementación en memoria del repositorio */
    @Override
    public Optional<Usuario> obtenerPorCredenciales(String nombreUsuario,
            String contraseniaCifrada) {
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
