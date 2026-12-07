package coordinacionmedica.utilidad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @author andre
 */
public final class Cifrador {

    private static final String ALGORITMO = "SHA-256";
    private static final int MASCARA_BYTE = 0xff;

    private Cifrador() {
    }

    /* Sección: cifrado de contraseñas */
    public static String generarCifradoSHA256(String dato) {
        try {
            MessageDigest resumidor = MessageDigest.getInstance(ALGORITMO);
            byte[] resumen = resumidor.digest(dato.getBytes(StandardCharsets.UTF_8));
            StringBuilder cadenaHexadecimal = new StringBuilder();
            for (byte valor : resumen) {
                String hexadecimal = Integer.toHexString(MASCARA_BYTE & valor);
                if (hexadecimal.length() == 1) {
                    cadenaHexadecimal.append('0');
                }
                cadenaHexadecimal.append(hexadecimal);
            }
            return cadenaHexadecimal.toString();
        } catch (NoSuchAlgorithmException excepcion) {
            throw new IllegalStateException("Error al cifrar la informacion", excepcion);
        }
    }
}
