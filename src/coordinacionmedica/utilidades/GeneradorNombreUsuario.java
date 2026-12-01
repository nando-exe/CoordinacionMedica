/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.utilidades;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/**
 * Genera el nombre de usuario: primera letra del nombre + apellido paterno
 * (Juan Perez -> jperez). Si ya existe, agrega un numero (jperez2, jperez3...).
 *
 * @author andre
 */
public final class GeneradorNombreUsuario {

    // nombreUsuario es VARCHAR(20): se reservan 3 caracteres para el numero
    private static final int LONGITUD_MAXIMA_BASE = 17;
    private static final String BASE_POR_DEFECTO = "usuario";

    private GeneradorNombreUsuario() {
    }

    /**
     * Arma la base sin acentos, espacios ni simbolos. Si no hay apellido paterno
     * usa el materno; si no hay ninguno, usa el nombre completo.
     */
    public static String generarBase(String nombre, String apellidoPaterno, String apellidoMaterno) {
        String nombreLimpio = normalizar(nombre);
        String apellido = normalizar(apellidoPaterno);
        if (apellido.isEmpty()) {
            apellido = normalizar(apellidoMaterno);
        }

        String base;
        if (apellido.isEmpty()) {
            base = nombreLimpio;
        } else if (nombreLimpio.isEmpty()) {
            base = apellido;
        } else {
            base = nombreLimpio.charAt(0) + apellido;
        }

        if (base.isEmpty()) {
            base = BASE_POR_DEFECTO;
        }
        return base.length() > LONGITUD_MAXIMA_BASE ? base.substring(0, LONGITUD_MAXIMA_BASE) : base;
    }

    /**
     * Elige el primer nombre libre: la base si no existe, si no la base con el
     * siguiente numero despues del mayor encontrado (jperez -> jperez2).
     *
     * @param existentes nombres ya registrados iguales a la base o base + numero
     */
    public static String siguienteDisponible(String base, List<String> existentes) {
        if (!existentes.contains(base)) {
            return base;
        }
        int mayor = 1;
        for (String existente : existentes) {
            String sufijo = existente.substring(base.length());
            if (!sufijo.isEmpty() && sufijo.matches("[0-9]+")) {
                mayor = Math.max(mayor, Integer.parseInt(sufijo));
            }
        }
        return base + (mayor + 1);
    }

    // Quita acentos (la ñ queda como n), pasa a minusculas y deja solo letras a-z
    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z]", "");
    }
}
