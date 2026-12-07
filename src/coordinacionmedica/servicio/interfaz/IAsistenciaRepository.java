/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.pojo.Asistencia;
import coordinacionmedica.servicio.pojo.enumeraciones.EstadoAsistencia;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author andre
 */
public interface IAsistenciaRepository {

    public Optional<Asistencia> obtenerAsistencia(int idAsignacion, LocalDate fecha) throws SQLException;

    public List<Asistencia> obtenerAsistencias(int idAsignacion) throws SQLException;
    public boolean registrarEntrada(Asistencia asistencia) throws SQLException;

    public boolean registrarSalida(int idAsistencia, LocalTime horaSalida,
            EstadoAsistencia estado) throws SQLException;

    public boolean registrarExtemporanea(Asistencia asistencia) throws SQLException;

    public boolean modificarAExtemporanea(Asistencia asistencia) throws SQLException;
}
