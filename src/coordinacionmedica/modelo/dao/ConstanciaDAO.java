package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.entidad.Constancia;
import coordinacionmedica.servicio.entidad.enumeracion.EstadoValidacionConstancia;
import coordinacionmedica.servicio.excepcion.ConfirmacionTransaccionExcepcion;
import coordinacionmedica.servicio.interfaz.IConstanciaRepositorio;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Mgg12
 */
public class ConstanciaDAO implements IConstanciaRepositorio {

    /* Sección: consultas SQL de constancias */
    /* Si la constancia ya existe se muestran los nombres que se guardaron al generarla, para
       que el documento no cambie aunque despues se corrijan los datos del estudiante */
    private static final String SELECCION_CONSTANCIA =
            "SELECT inscripcion.idInscripcion, inscripcion.periodo, " +
            "COALESCE(constancia.idConstancia, 0) AS idConstancia, constancia.folio, " +
            "constancia.fechaEmision, constancia.estado, estudiante.matricula, " +
            "COALESCE(NULLIF(constancia.nombreEstudiante, ''), CONCAT_WS(' ', " +
            "persona.nombre, persona.apellidoPaterno, persona.apellidoMaterno)) " +
            "AS nombreEstudiante, " +
            "COALESCE(NULLIF(constancia.nombreCurso, ''), curso.nombre) AS nombreCurso, " +
            "curso.horario AS horarioCurso " +
            "FROM Inscripciones inscripcion " +
            "JOIN Estudiantes estudiante ON estudiante.idEstudiante = inscripcion.idEstudiante " +
            "JOIN Personas persona ON persona.idPersona = estudiante.idPersona " +
            "JOIN Cursos curso ON curso.idCurso = inscripcion.idCurso " +
            "LEFT JOIN Constancias constancia " +
            "ON constancia.idInscripcion = inscripcion.idInscripcion ";
    private static final String CONSULTA_CONSTANCIAS_DEL_CURSO =
            SELECCION_CONSTANCIA + "WHERE inscripcion.idCurso = ? AND inscripcion.estaActiva = 1 " +
            "ORDER BY nombreEstudiante";
    private static final String CONSULTA_CONSTANCIAS_PENDIENTES =
            SELECCION_CONSTANCIA + "WHERE constancia.estado = 'PENDIENTE_DE_VALIDAR' " +
            "ORDER BY constancia.fechaEmision, constancia.folio";
    private static final String CONSULTA_CONSTANCIA_POR_ID =
            SELECCION_CONSTANCIA + "WHERE constancia.idConstancia = ?";
    private static final String INSERTAR_CONSTANCIA =
            "INSERT INTO Constancias (idInscripcion, folio, fechaEmision, nombreCurso, " +
            "nombreEstudiante, periodo, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";

    /* La condicion sobre el estado evita validar dos veces la misma constancia si dos
       sesiones la validan al mismo tiempo */
    private static final String VALIDAR_CONSTANCIA =
            "UPDATE Constancias SET estado = 'VALIDADA' " +
            "WHERE idConstancia = ? AND estado = 'PENDIENTE_DE_VALIDAR'";

    /* Sección: generación de constancias */
    @Override
    public List<Constancia> consultarConstanciasDelCurso(int idCurso) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_CONSTANCIAS_DEL_CURSO)) {
            consulta.setInt(1, idCurso);
            try (ResultSet resultado = consulta.executeQuery()) {
                return mapearConstancias(resultado);
            }
        }
    }

    @Override
    public void registrarConstancias(List<Constancia> constancias) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement consulta = conexion.prepareStatement(INSERTAR_CONSTANCIA)) {
                for (Constancia constancia : constancias) {
                    consulta.setInt(1, constancia.obtenerIdInscripcion());
                    consulta.setString(2, constancia.obtenerFolio());
                    consulta.setDate(3, Date.valueOf(LocalDate.parse(
                            constancia.obtenerFechaEmision())));
                    consulta.setString(4, constancia.obtenerNombreCurso());
                    consulta.setString(5, constancia.obtenerNombreEstudiante());
                    consulta.setString(6, constancia.obtenerPeriodo());
                    consulta.setString(7, constancia.obtenerEstado().name());
                    consulta.addBatch();
                }
                consulta.executeBatch();
                confirmarTransaccion(conexion);
            } catch (ConfirmacionTransaccionExcepcion excepcion) {
                throw excepcion;
            } catch (SQLException excepcion) {
                conexion.rollback();
                throw excepcion;
            }
        }
    }

    /* Sección: validación de constancias */
    @Override
    public List<Constancia> obtenerConstanciasPendientes() throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_CONSTANCIAS_PENDIENTES);
                ResultSet resultado = consulta.executeQuery()) {
            return mapearConstancias(resultado);
        }
    }

    @Override
    public Constancia obtenerConstanciaPorId(int idConstancia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_CONSTANCIA_POR_ID)) {
            consulta.setInt(1, idConstancia);
            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return mapearConstancia(resultado);
                }
                return null;
            }
        }
    }

    @Override
    public void validarConstancia(int idConstancia) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement consulta = conexion.prepareStatement(VALIDAR_CONSTANCIA)) {
                consulta.setInt(1, idConstancia);
                consulta.executeUpdate();
                confirmarTransaccion(conexion);
            } catch (ConfirmacionTransaccionExcepcion excepcion) {
                throw excepcion;
            } catch (SQLException excepcion) {
                conexion.rollback();
                throw excepcion;
            }
        }
    }

    /* Sección: confirmación de la transacción */
    private void confirmarTransaccion(Connection conexion) throws SQLException {
        try {
            conexion.commit();
        } catch (SQLException excepcion) {
            try {
                conexion.rollback();
            } catch (SQLException excepcionAlRevertir) {
                excepcion.addSuppressed(excepcionAlRevertir);
            }
            throw new ConfirmacionTransaccionExcepcion(
                    "No se pudo confirmar la transaccion", excepcion);
        }
    }

    /* Sección: conversión de cada fila del resultado a su entidad */
    private List<Constancia> mapearConstancias(ResultSet resultado) throws SQLException {
        List<Constancia> constancias = new ArrayList<>();
        while (resultado.next()) {
            constancias.add(mapearConstancia(resultado));
        }
        return constancias;
    }

    private Constancia mapearConstancia(ResultSet resultado) throws SQLException {
        Constancia constancia = new Constancia();
        constancia.establecerIdConstancia(resultado.getInt("idConstancia"));
        constancia.establecerIdInscripcion(resultado.getInt("idInscripcion"));
        constancia.establecerFolio(resultado.getString("folio"));
        constancia.establecerFechaEmision(resultado.getString("fechaEmision"));
        constancia.establecerNombreEstudiante(resultado.getString("nombreEstudiante"));
        constancia.establecerMatricula(resultado.getString("matricula"));
        constancia.establecerNombreCurso(resultado.getString("nombreCurso"));
        constancia.establecerHorarioCurso(resultado.getString("horarioCurso"));
        constancia.establecerPeriodo(resultado.getString("periodo"));
        String estado = resultado.getString("estado");
        if (estado != null) {
            constancia.establecerEstado(EstadoValidacionConstancia.valueOf(estado));
        }
        return constancia;
    }
}
