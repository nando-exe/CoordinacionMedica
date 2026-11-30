/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package coordinacionmedica.servicio.pojo.enumeraciones;

import java.time.DayOfWeek;

/**
 *
 * @author andre
 */
public enum DiaSemana {
    LUNES, MARTES, MIERCOLES, JUEVES, VIERNES, SABADO, DOMINGO;

    /**
     * Convierte el dia de java.time (MONDAY..SUNDAY) al dia del sistema.
     * Ambos siguen el mismo orden, de lunes a domingo.
     */
    public static DiaSemana desde(DayOfWeek dia) {
        return values()[dia.getValue() - 1];
    }
}
