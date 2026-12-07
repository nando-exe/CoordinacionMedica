/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IAsignacionRepository;
import coordinacionmedica.servicio.pojo.Asignacion;
import coordinacionmedica.servicio.pojo.Horario;
import coordinacionmedica.servicio.pojo.enumeraciones.DiaSemana;
import coordinacionmedica.servicio.pojo.enumeraciones.EstatusAsignacion;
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
 *
 * @author andre
 */
public class AsignacionDAO implements IAsignacionRepository {

    private static final String CONSULTA_OBTENER_ACTIVA =
            "SELECT idAsignacion, idEstudiante, fechaInicio, fechaFin, estatus "
            + "FROM Asignaciones "
            + "WHERE idEstudiante = ? AND estatus = 'ACTIVA' "
            + "AND fechaInicio <= ? AND (fechaFin IS NULL OR fechaFin >= ?) "
            + "ORDER BY fechaInicio DESC "
            + "LIMIT 1";

    //Se usa order by para ordenar los dias de LUNES a DOMINGO
    private static final String CONSULTA_OBTENER_HORARIOS =
            "SELECT idHorario, idAsignacion, diaDeLaSemana, horaEntrada, horaSalida "
            + "FROM Horarios "
            + "WHERE idAsignacion = ? "
            + "ORDER BY diaDeLaSemana";

    @Override
    public Optional<Asignacion> obtenerAsignacionActiva(int idEstudiante, LocalDate fecha) throws SQLException {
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
                asignacion.setHorarios(obtenerHorarios(conexion, asignacion.getIdAsignacion()));
                return Optional.of(asignacion);
            }
        }
    }

    private List<Horario> obtenerHorarios(Connection conexion, int idAsignacion) throws SQLException {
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
    
    
    
    
    private Asignacion mapearAsignacion(ResultSet resultado) throws SQLException {
        Asignacion asignacion = new Asignacion();
        asignacion.setIdAsignacion(resultado.getInt("idAsignacion"));
        asignacion.setIdEstudiante(resultado.getInt("idEstudiante"));
        asignacion.setFechaInicio(resultado.getDate("fechaInicio").toLocalDate());
        Date fechaFin = resultado.getDate("fechaFin");
        if (fechaFin != null) {
            asignacion.setFechaFin(fechaFin.toLocalDate());
        }
        asignacion.setEstatus(EstatusAsignacion.valueOf(resultado.getString("estatus")));
        return asignacion;
    }

    private Horario mapearHorario(ResultSet resultado) throws SQLException {
        Horario horario = new Horario();
        horario.setIdHorario(resultado.getInt("idHorario"));
        horario.setIdAsignacion(resultado.getInt("idAsignacion"));
        horario.setDiaDeLaSemana(DiaSemana.valueOf(resultado.getString("diaDeLaSemana")));
        horario.setHoraEntrada(resultado.getTime("horaEntrada").toLocalTime());
        horario.setHoraSalida(resultado.getTime("horaSalida").toLocalTime());
        return horario;
    }
}
