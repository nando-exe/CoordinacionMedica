package coordinacionmedica.servicio.entidad;

import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author yajseel
 */
public class BloqueHorario {

    private final List<DiaSemana> dias;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;

    public BloqueHorario(List<DiaSemana> dias, LocalTime horaInicio, LocalTime horaFin) {
        this.dias = Guardia.ordenarDias(dias);
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public List<DiaSemana> obtenerDias() {
        return new ArrayList<>(dias);
    }

    public LocalTime obtenerHoraInicio() {
        return horaInicio;
    }

    public LocalTime obtenerHoraFin() {
        return horaFin;
    }

    public boolean verificarSiCoincideCon(Guardia guardia) {
        return dias.equals(guardia.obtenerDias()) &&
                horaInicio.equals(guardia.obtenerHoraInicio()) &&
                horaFin.equals(guardia.obtenerHoraFin());
    }

    @Override
    public String toString() {
        return Guardia.formatearHorario(dias, horaInicio, horaFin);
    }
}
