/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Usuario;
import java.sql.SQLException;
import java.util.Optional;

/**
 *
 * @author andre
 */
public interface IUsuarioRepository {

    /**
     * Busca al usuario que coincide con las credenciales indicadas.
     *
     * @param nombreUsuario nombre de usuario capturado
     * @param contraseniaCifrada contrasenia ya cifrada en SHA-256
     * @return el usuario completo, o vacio si las credenciales no coinciden
     */
    public Optional<Usuario> obtenerPorCredenciales(String nombreUsuario, String contraseniaCifrada) throws SQLException;
}
