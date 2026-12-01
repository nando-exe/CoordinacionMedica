/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IUsuarioRepository;
import coordinacionmedica.servicio.pojo.Usuario;
import coordinacionmedica.utilidades.Utilidades;
import java.sql.SQLException;
import java.util.Optional;

/**
 *
 * @author andre
 */
public class UsuarioService {
    private final IUsuarioRepository usuarioRepository;

    public UsuarioService(IUsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Optional<Usuario> iniciarSesion(String nombreUsuario, String contrasenia) throws SQLException {
        String contraseniaCifrada = Utilidades.generarCifradoSHA256(contrasenia);
        return usuarioRepository.obtenerPorCredenciales(nombreUsuario, contraseniaCifrada);
    }

    public Optional<String> obtenerNombreUsuario(int idUsuario) throws SQLException {
        return usuarioRepository.obtenerNombreUsuario(idUsuario);
    }
}
