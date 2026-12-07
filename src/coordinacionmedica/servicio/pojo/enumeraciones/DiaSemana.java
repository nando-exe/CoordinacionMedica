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

    public static DiaSemana desde(DayOfWeek dia) {
        return values()[dia.getValue() - 1];
    }
}
