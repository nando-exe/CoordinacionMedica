package coordinacionmedica.servicio.pojo.enumeraciones;

/**
 * Resultados posibles al registrar personal (CU-19).
 *
 * @author Lily Reyes Javier Yajseel
 */
public enum ResultadoRegistroPersonal {
    REGISTRADO, REGISTRADO_CON_ENVIO_PENDIENTE, CAMPOS_INCOMPLETOS, CORREO_INVALIDO,
    CORREO_DUPLICADO
}
