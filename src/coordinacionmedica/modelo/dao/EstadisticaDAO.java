package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IEstadisticaRepositorio;
import coordinacionmedica.servicio.entidad.EstadisticaResumen;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Mgg12
 */
public class EstadisticaDAO implements IEstadisticaRepositorio {

    /* Sección: consultas de estadísticas por tipo */
    @Override
    public List<EstadisticaResumen> consultarEstadisticasCursos(String periodo, int anioResidencia)
            throws SQLException {
        StringBuilder consulta = new StringBuilder(
                "SELECT Cursos.nombre AS categoria, COUNT(Inscripciones.idInscripcion) AS total, " +
                "IF(Cursos.estaActivo = 1, 'Activo', 'Inactivo') AS detalle " +
                "FROM Cursos " +
                "LEFT JOIN Inscripciones ON Inscripciones.idCurso = Cursos.idCurso " +
                "AND Inscripciones.estaActiva = TRUE ");
        if (periodo != null && !periodo.trim().isEmpty()) {
            consulta.append("AND Inscripciones.periodo = ? ");
        }
        consulta.append("LEFT JOIN Estudiantes ON Estudiantes.idEstudiante = " +
                "Inscripciones.idEstudiante ");
        if (anioResidencia > 0) {
            consulta.append("WHERE Estudiantes.anioResidencia = ? ");
        }
        consulta.append("GROUP BY Cursos.idCurso, Cursos.nombre, Cursos.estaActivo ORDER BY " +
                "total DESC, Cursos.nombre");

        List<EstadisticaResumen> lista = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta.toString())) {
            int indice = 1;
            if (periodo != null && !periodo.trim().isEmpty()) {
                sentencia.setString(indice++, periodo.trim());
            }
            if (anioResidencia > 0) {
                sentencia.setInt(indice, anioResidencia);
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(new EstadisticaResumen(
                            resultado.getString("categoria"),
                            resultado.getInt("total"),
                            "Estado: " + resultado.getString("detalle")));
                }
            }
        }
        return lista;
    }

    @Override
    public List<EstadisticaResumen> consultarEstadisticasAreas(int anioResidencia)
            throws SQLException {
        StringBuilder consulta = new StringBuilder(
                "SELECT Areas.nombre AS categoria, COUNT(AreaEstudiante.idAreaEstudiante) AS " +
                "total, " +
                "COALESCE(Areas.descripcion, 'Sin descripcion') AS detalle " +
                "FROM Areas " +
                "LEFT JOIN AreaEstudiante ON AreaEstudiante.idArea = Areas.idArea " +
                "LEFT JOIN Estudiantes ON Estudiantes.idEstudiante = " +
                "AreaEstudiante.idEstudiante ");
        if (anioResidencia > 0) {
            consulta.append("WHERE Estudiantes.anioResidencia = ? ");
        }
        consulta.append("GROUP BY Areas.idArea, Areas.nombre, Areas.descripcion ORDER BY total " +
                "DESC, Areas.nombre");

        return ejecutarConsultaSimple(consulta.toString(), anioResidencia);
    }

    @Override
    public List<EstadisticaResumen> consultarEstadisticasHorarios(int anioResidencia)
            throws SQLException {
        StringBuilder consulta = new StringBuilder(
                "SELECT Horarios.diaDeLaSemana AS categoria, COUNT(Horarios.idHorario) AS total, " +
                "'Horarios asignados' AS detalle " +
                "FROM Horarios " +
                "INNER JOIN Asignaciones ON Asignaciones.idAsignacion = Horarios.idAsignacion " +
                "INNER JOIN Estudiantes ON Estudiantes.idEstudiante = " +
                "Asignaciones.idEstudiante ");
        if (anioResidencia > 0) {
            consulta.append("WHERE Estudiantes.anioResidencia = ? ");
        }
        consulta.append("GROUP BY Horarios.diaDeLaSemana ORDER BY Horarios.diaDeLaSemana");

        return ejecutarConsultaSimple(consulta.toString(), anioResidencia);
    }

    @Override
    public List<EstadisticaResumen> consultarEstadisticasAsistencias(int anioResidencia)
            throws SQLException {
        StringBuilder consulta = new StringBuilder(
                "SELECT Asistencias.estado AS categoria, COUNT(Asistencias.idAsistencia) AS total, "
                + "'Registros de asistencia' AS detalle " +
                "FROM Asistencias " +
                "INNER JOIN Asignaciones ON Asignaciones.idAsignacion = Asistencias.idAsignacion " +
                "INNER JOIN Estudiantes ON Estudiantes.idEstudiante = " +
                "Asignaciones.idEstudiante ");
        if (anioResidencia > 0) {
            consulta.append("WHERE Estudiantes.anioResidencia = ? ");
        }
        consulta.append("GROUP BY Asistencias.estado ORDER BY total DESC");

        return ejecutarConsultaSimple(consulta.toString(), anioResidencia);
    }

    /* Sección: ejecución de consultas y conversión de cada fila del resultado a su entidad */
    private List<EstadisticaResumen> ejecutarConsultaSimple(String consulta, int anioResidencia)
            throws SQLException {
        List<EstadisticaResumen> lista = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            if (anioResidencia > 0) {
                sentencia.setInt(1, anioResidencia);
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(new EstadisticaResumen(
                            resultado.getString("categoria"),
                            resultado.getInt("total"),
                            resultado.getString("detalle")));
                }
            }
        }
        return lista;
    }
}
