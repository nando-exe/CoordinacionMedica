/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Usuario;
import java.sql.SQLException;
import java.util.List;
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

    /**
     * Obtiene los nombres de usuario iguales a la base o a la base seguida de
     * numeros (jperez, jperez2, jperez3...), para elegir uno disponible.
     *
     * @param base nombre de usuario base, solo letras minusculas
     * @return los nombres que ya existen; lista vacia si ninguno
     */
    public List<String> obtenerNombresUsuarioSimilares(String base) throws SQLException;

    /**
     * @return el nombre de usuario del id indicado, o vacio si no existe
     */
    public Optional<String> obtenerNombreUsuario(int idUsuario) throws SQLException;
}
