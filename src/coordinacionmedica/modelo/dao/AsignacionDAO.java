package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IAsignacionRepositorio;
import coordinacionmedica.servicio.entidad.Asignacion;
import coordinacionmedica.servicio.entidad.Horario;
import coordinacionmedica.servicio.entidad.enumeracion.DiaSemana;
import coordinacionmedica.servicio.entidad.enumeracion.EstatusAsignacion;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author andre
 */
public class AsignacionDAO implements IAsignacionRepositorio {

    /* Sección: consultas SQL de asignaciones */
    private static final String CONSULTA_OBTENER_ACTIVA =
            "SELECT idAsignacion, idEstudiante, fechaInicio, fechaFin, estatus " +
            "FROM Asignaciones " +
            "WHERE idEstudiante = ? AND estatus = 'ACTIVA' " +
            "AND fechaInicio <= ? AND (fechaFin IS NULL OR fechaFin >= ?) " +
            "ORDER BY fechaInicio DESC " +
            "LIMIT 1";

    // Se ordena por dia para que el horario salga de lunes a domingo
    private static final String CONSULTA_OBTENER_HORARIOS =
            "SELECT idHorario, idAsignacion, diaDeLaSemana, horaEntrada, horaSalida " +
            "FROM Horarios " +
            "WHERE idAsignacion = ? " +
            "ORDER BY diaDeLaSemana";

    /* Sección: consulta de la asignación activa con sus horarios */
    @Override
    public Optional<Asignacion> obtenerAsignacionActiva(int idEstudiante,
            LocalDate fecha) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_OBTENER_ACTIVA)) {

            Date fechaSql = Date.valueOf(fecha);
            consulta.setInt(1, idEstudiante);
            consulta.setDate(2, fechaSql);
            consulta.setDate(3, fechaSql);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }
                Asignacion asignacion = mapearAsignacion(resultado);
                asignacion.establecerHorarios(obtenerHorarios(conexion,
                        asignacion.obtenerIdAsignacion()));
                return Optional.of(asignacion);
            }
        }
    }

    private List<Horario> obtenerHorarios(Connection conexion,
            int idAsignacion) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(CONSULTA_OBTENER_HORARIOS)) {
            consulta.setInt(1, idAsignacion);

            try (ResultSet resultado = consulta.executeQuery()) {
                List<Horario> horarios = new ArrayList<>();
                while (resultado.next()) {
                    horarios.add(mapearHorario(resultado));
                }
                return horarios;
            }
        }
    }

    /* Sección: conversión de cada fila del resultado a su entidad */
    private Asignacion mapearAsignacion(ResultSet resultado) throws SQLException {
        Asignacion asignacion = new Asignacion();
        asignacion.establecerIdAsignacion(resultado.getInt("idAsignacion"));
        asignacion.establecerIdEstudiante(resultado.getInt("idEstudiante"));
        asignacion.establecerFechaInicio(resultado.getDate("fechaInicio").toLocalDate());
        Date fechaFin = resultado.getDate("fechaFin");
        if (fechaFin != null) {
            asignacion.establecerFechaFin(fechaFin.toLocalDate());
        }
        asignacion.establecerEstatus(EstatusAsignacion.valueOf(resultado.getString("estatus")));
        return asignacion;
    }

    private Horario mapearHorario(ResultSet resultado) throws SQLException {
        Horario horario = new Horario();
        horario.establecerIdHorario(resultado.getInt("idHorario"));
        horario.establecerIdAsignacion(resultado.getInt("idAsignacion"));
        horario.establecerDiaDeLaSemana(DiaSemana.valueOf(resultado.getString("diaDeLaSemana")));
        horario.establecerHoraEntrada(resultado.getTime("horaEntrada").toLocalTime());
        horario.establecerHoraSalida(resultado.getTime("horaSalida").toLocalTime());
        return horario;
    }
}
