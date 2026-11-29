/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio;

import coordinacionmedica.servicio.interfaz.IUsuarioRepository;
import coordinacionmedica.servicio.pojo.Usuario;
import coordinacionmedica.utilidades.Utilidades;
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

    /**
     * Busca al usuario con las credenciales indicadas. La contrasenia se
     * recibe en texto plano y se cifra antes de consultarla.
     *
     * @return el usuario completo, o vacio si las credenciales no coinciden
     */
    public Optional<Usuario> iniciarSesion(String nombreUsuario, String contrasenia) {
        String contraseniaCifrada = Utilidades.generarCifradoSHA256(contrasenia);
        return usuarioRepository.obtenerPorCredenciales(nombreUsuario, contraseniaCifrada);
    }
}
