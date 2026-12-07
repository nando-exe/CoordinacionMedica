package coordinacionmedica.servicio.entidad.enumeracion;

import java.time.DayOfWeek;

/**
 * @author andre
 */
public enum DiaSemana {
    LUNES, MARTES, MIERCOLES, JUEVES, VIERNES, SABADO, DOMINGO;

    public static DiaSemana convertirDesde(DayOfWeek dia) {
        return values()[dia.getValue() - 1];
    }
}
