package coordinacionmedica.servicio.entidad;

import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import java.time.LocalTime;

/**
 * @author yajseel
 */
public class TramoDeGuardia {

    public static final int MINUTOS_DEL_DIA = 24 * 60;
    private static final LocalTime ULTIMO_MINUTO_DEL_DIA = LocalTime.of(23, 59);

    private final DiaSemana dia;
    private final int minutoInicio;
    private final int minutoFin;

    public TramoDeGuardia(DiaSemana dia, int minutoInicio, int minutoFin) {
        this.dia = dia;
        this.minutoInicio = minutoInicio;
        this.minutoFin = minutoFin;
    }

    public DiaSemana obtenerDia() {
        return dia;
    }

    public int obtenerMinutoInicio() {
        return minutoInicio;
    }

    public int obtenerMinutoFin() {
        return minutoFin;
    }

    public boolean verificarSiSeEnciman(TramoDeGuardia otroTramo) {
        return dia == otroTramo.dia && minutoInicio < otroTramo.minutoFin &&
                otroTramo.minutoInicio < minutoFin;
    }

    public boolean verificarSiCabeEn(Horario horario) {
        return dia == horario.obtenerDiaDeLaSemana() &&
                convertirAMinutos(horario.obtenerHoraEntrada()) <= minutoInicio &&
                convertirSalidaAMinutos(horario.obtenerHoraSalida()) >= minutoFin;
    }

    public static int convertirAMinutos(LocalTime hora) {
        return hora.getHour() * 60 + hora.getMinute();
    }

    private static int convertirSalidaAMinutos(LocalTime horaSalida) {
        if (!horaSalida.isBefore(ULTIMO_MINUTO_DEL_DIA)) {
            return MINUTOS_DEL_DIA;
        }
        return convertirAMinutos(horaSalida);
    }
}
