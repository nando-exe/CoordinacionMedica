package coordinacionmedica.utilidad;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/**
 * @author andre
 */
public final class GeneradorNombreUsuario {

    // nombreUsuario es VARCHAR(20): se reservan 3 caracteres para el numero
    private static final int LONGITUD_MAXIMA_BASE = 17;
    private static final String BASE_POR_DEFECTO = "usuario";

    private GeneradorNombreUsuario() {
    }

    /* Sección: generación del nombre de usuario */
    public static String generarBase(String nombre, String apellidoPaterno,
            String apellidoMaterno) {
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
        return base.length() > LONGITUD_MAXIMA_BASE ? base.substring(0, LONGITUD_MAXIMA_BASE) :
                base;
    }

    public static String obtenerSiguienteDisponible(String base, List<String> existentes) {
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

    /* Sección: normalización del texto */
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
