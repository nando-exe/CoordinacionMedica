package coordinacionmedica.servicio.entidad;

import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @author yajseel
 */
public class Guardia {

    public static final int LONGITUD_MAXIMA_NOMBRE = 80;
    public static final int LONGITUD_MAXIMA_DESCRIPCION = 255;
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final String TEXTO_DIA_SIGUIENTE = " (termina al día siguiente)";
    private static final String[] ABREVIATURAS_DE_DIAS = {"Lun", "Mar", "Mié", "Jue", "Vie",
        "Sáb", "Dom"};

    private int idGuardia;
    private String nombre;
    private String descripcion;
    private List<DiaSemana> dias = new ArrayList<>();
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private EstudianteDeGuardia estudiante;
    private boolean estaActiva;

    public Guardia() {
    }

    public Guardia(int idGuardia, String nombre, String descripcion, List<DiaSemana> dias,
            LocalTime horaInicio, LocalTime horaFin, boolean estaActiva) {
        this.idGuardia = idGuardia;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.dias = ordenarDias(dias);
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estaActiva = estaActiva;
    }

    public int obtenerIdGuardia() {
        return idGuardia;
    }

    public void establecerIdGuardia(int idGuardia) {
        this.idGuardia = idGuardia;
    }

    public String obtenerNombre() {
        return nombre;
    }

    public void establecerNombre(String nombre) {
        this.nombre = nombre;
    }

    public String obtenerDescripcion() {
        return descripcion;
    }

    public void establecerDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<DiaSemana> obtenerDias() {
        return new ArrayList<>(dias);
    }

    public void establecerDias(List<DiaSemana> dias) {
        this.dias = ordenarDias(dias);
    }

    public LocalTime obtenerHoraInicio() {
        return horaInicio;
    }

    public void establecerHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime obtenerHoraFin() {
        return horaFin;
    }

    public void establecerHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    public EstudianteDeGuardia obtenerEstudiante() {
        return estudiante;
    }

    public void establecerEstudiante(EstudianteDeGuardia estudiante) {
        this.estudiante = estudiante;
    }

    public boolean obtenerEstaActiva() {
        return estaActiva;
    }

    public void establecerEstaActiva(boolean estaActiva) {
        this.estaActiva = estaActiva;
    }

    public String obtenerHorario() {
        String horario = formatearHorario(dias, horaInicio, horaFin);
        return verificarSiTerminaAlDiaSiguiente() ? horario + TEXTO_DIA_SIGUIENTE : horario;
    }

    public boolean verificarSiTerminaAlDiaSiguiente() {
        return horaInicio != null && horaFin != null && horaFin.isBefore(horaInicio);
    }

    public List<TramoDeGuardia> obtenerTramos() {
        List<TramoDeGuardia> tramos = new ArrayList<>();
        int minutoInicio = TramoDeGuardia.convertirAMinutos(horaInicio);
        int minutoFin = TramoDeGuardia.convertirAMinutos(horaFin);
        for (DiaSemana dia : dias) {
            if (!verificarSiTerminaAlDiaSiguiente()) {
                tramos.add(new TramoDeGuardia(dia, minutoInicio, minutoFin));
            } else {
                tramos.add(new TramoDeGuardia(dia, minutoInicio,
                        TramoDeGuardia.MINUTOS_DEL_DIA));
                agregarTramoDelDiaSiguiente(tramos, dia, minutoFin);
            }
        }
        return tramos;
    }

    private void agregarTramoDelDiaSiguiente(List<TramoDeGuardia> tramos, DiaSemana dia,
            int minutoFin) {
        if (minutoFin > 0) {
            tramos.add(new TramoDeGuardia(obtenerDiaSiguiente(dia), 0, minutoFin));
        }
    }

    public static DiaSemana obtenerDiaSiguiente(DiaSemana dia) {
        DiaSemana[] diasDeLaSemana = DiaSemana.values();
        return diasDeLaSemana[(dia.ordinal() + 1) % diasDeLaSemana.length];
    }

    public static String formatearHorario(List<DiaSemana> dias, LocalTime horaInicio,
            LocalTime horaFin) {
        List<String> nombres = new ArrayList<>();
        for (DiaSemana dia : dias) {
            nombres.add(obtenerAbreviaturaDelDia(dia));
        }
        String horas = horaInicio == null || horaFin == null ? "" :
                " " + horaInicio.format(FORMATO_HORA) + "-" + horaFin.format(FORMATO_HORA);
        return String.join(", ", nombres) + horas;
    }

    public static String obtenerAbreviaturaDelDia(DiaSemana dia) {
        return ABREVIATURAS_DE_DIAS[dia.ordinal()];
    }

    public static List<DiaSemana> ordenarDias(List<DiaSemana> dias) {
        List<DiaSemana> diasOrdenados = new ArrayList<>();
        for (DiaSemana dia : DiaSemana.values()) {
            if (dias.contains(dia)) {
                diasOrdenados.add(dia);
            }
        }
        return diasOrdenados;
    }
}
