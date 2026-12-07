package coordinacionmedica.modelo;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * @author andre
 */
public final class ConexionBD {

    /* Sección: lectura de la configuración de la base de datos */
    private static final String ARCHIVO_PROPIEDADES = "database.properties";
    private static final Properties PROPIEDADES = new Properties();

    static {
        try (InputStream entrada = ConexionBD.class.getResourceAsStream(ARCHIVO_PROPIEDADES)) {
            if (entrada == null) {
                throw new IllegalStateException(
                        "Error: No se logro encontrar el archivo " + ARCHIVO_PROPIEDADES);
            }
            PROPIEDADES.load(entrada);
        } catch (IOException excepcion) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO_PROPIEDADES, excepcion);
        }
    }

    /* Sección: apertura de conexiones */
    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName(PROPIEDADES.getProperty("db.driver"));
        } catch (ClassNotFoundException excepcion) {
            throw new SQLException("No se encontro el driver de conexion", excepcion);
        }
        return DriverManager.getConnection(PROPIEDADES.getProperty("db.url"),
                PROPIEDADES.getProperty("db.user"), PROPIEDADES.getProperty("db.password"));
    }
}
