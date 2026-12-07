package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IEstudianteRepositorio;
import coordinacionmedica.servicio.entidad.Area;
import coordinacionmedica.servicio.entidad.Estudiante;
import coordinacionmedica.servicio.entidad.Persona;
import coordinacionmedica.servicio.entidad.Tutor;
import coordinacionmedica.servicio.entidad.Usuario;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author andre
 */
public class EstudianteDAO implements IEstudianteRepositorio {

    /* Sección: consultas SQL de estudiantes */
    static final String SELECT_ESTUDIANTE_COMPLETO =
            "SELECT estudiante.idEstudiante, estudiante.matricula, " +
            "estudiante.anioResidencia, estudiante.fechaNacimiento, estudiante.sexo, " +
            "estudiante.telefono, " +
            "persona.idPersona, persona.idUsuario, persona.nombre, " +
            "persona.apellidoPaterno, persona.apellidoMaterno, " +
            "tutor.idTutor, tutor.nombre AS nombreTutor, " +
            "tutor.apellidoPaterno AS apellidoPaternoTutor, " +
            "tutor.apellidoMaterno AS apellidoMaternoTutor, tutor.especialidad, " +
            "area.idArea, area.nombre AS nombreArea, area.descripcion AS descripcionArea " +
            "FROM Estudiantes estudiante " +
            "INNER JOIN Personas persona ON persona.idPersona = estudiante.idPersona " +
            "LEFT JOIN Tutores tutor ON tutor.idTutor = estudiante.idTutor " +
            "LEFT JOIN AreaEstudiante areaEstudiante " +
            "ON areaEstudiante.idAreaEstudiante = (" +
            "SELECT areaReciente.idAreaEstudiante FROM AreaEstudiante areaReciente " +
            "WHERE areaReciente.idEstudiante = estudiante.idEstudiante " +
            "ORDER BY areaReciente.fechaAsignacion DESC, areaReciente.idAreaEstudiante DESC " +
            "LIMIT 1) " +
            "LEFT JOIN Areas area ON area.idArea = areaEstudiante.idArea ";

    static final String ORDEN_ESTUDIANTE =
            "ORDER BY persona.apellidoPaterno, persona.apellidoMaterno, persona.nombre";

    private static final String CONSULTA_OBTENER_POR_ID =
            SELECT_ESTUDIANTE_COMPLETO +
            "WHERE estudiante.idEstudiante = ?";

    private static final String CONSULTA_OBTENER_POR_ID_PERSONA =
            SELECT_ESTUDIANTE_COMPLETO +
            "WHERE estudiante.idPersona = ?";

    private static final String CONSULTA_BUSCAR =
            SELECT_ESTUDIANTE_COMPLETO +
            "WHERE estudiante.matricula LIKE ? " +
            "OR CONCAT_WS(' ', persona.nombre, persona.apellidoPaterno, " +
            "persona.apellidoMaterno) LIKE ? " +
            ORDEN_ESTUDIANTE;

    private static final String CONSULTA_ASIGNAR_TUTOR =
            "UPDATE Estudiantes SET idTutor = ? " +
            "WHERE idEstudiante = ?";

    private static final String CONSULTA_ASIGNAR_AREA =
            "INSERT INTO AreaEstudiante (idArea, idEstudiante) " +
            "SELECT ?, ? FROM DUAL " +
            "WHERE NOT ((" +
            "SELECT areaReciente.idArea FROM AreaEstudiante areaReciente " +
            "WHERE areaReciente.idEstudiante = ? " +
            "ORDER BY areaReciente.fechaAsignacion DESC, areaReciente.idAreaEstudiante DESC " +
            "LIMIT 1) <=> ?)";

    private static final String CONSULTA_REGISTRAR_USUARIO =
            "INSERT INTO Usuarios (nombreUsuario, contrasenia, rol, estaActivo) " +
            "VALUES (?, ?, ?, ?)";

    private static final String CONSULTA_REGISTRAR_PERSONA =
            "INSERT INTO Personas (idUsuario, nombre, apellidoPaterno, apellidoMaterno) " +
            "VALUES (?, ?, ?, ?)";

    private static final String CONSULTA_REGISTRAR_ESTUDIANTE =
            "INSERT INTO Estudiantes (idPersona, matricula, anioResidencia, " +
            "fechaNacimiento, sexo, telefono) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String CONSULTA_EXISTE_MATRICULA =
            "SELECT 1 FROM Estudiantes WHERE matricula = ? LIMIT 1";

    /* Sección: consulta, búsqueda y asignación de tutor y área */
    @Override
    public Optional<Estudiante> obtenerEstudiante(int idEstudiante) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_OBTENER_POR_ID)) {

            consulta.setInt(1, idEstudiante);
            ResultSet resultado = consulta.executeQuery();

            if (resultado.next()) {
                return Optional.of(mapearEstudiante(resultado));
            }
            return Optional.empty();
        }
    }

    @Override
    public Optional<Estudiante> obtenerEstudiantePorIdPersona(int idPersona) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta =
                conexion.prepareStatement(CONSULTA_OBTENER_POR_ID_PERSONA)) {

            consulta.setInt(1, idPersona);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearEstudiante(resultado));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public boolean asignarTutor(int idEstudiante, int idTutor) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_ASIGNAR_TUTOR)) {

            consulta.setInt(1, idTutor);
            consulta.setInt(2, idEstudiante);

            return consulta.executeUpdate() == 1;
        }
    }

    @Override
    public List<Estudiante> buscarEstudiantes(String criterio) throws SQLException {
        String patron = "%" + criterio.trim() + "%";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_BUSCAR)) {

            consulta.setString(1, patron);
            consulta.setString(2, patron);

            try (ResultSet resultado = consulta.executeQuery()) {
                List<Estudiante> estudiantes = new ArrayList<>();
                while (resultado.next()) {
                    estudiantes.add(mapearEstudiante(resultado));
                }
                return estudiantes;
            }
        }
    }

    @Override
    public boolean asignarArea(int idEstudiante, int idArea) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_ASIGNAR_AREA)) {

            consulta.setInt(1, idArea);
            consulta.setInt(2, idEstudiante);
            consulta.setInt(3, idEstudiante);
            consulta.setInt(4, idArea);

            return consulta.executeUpdate() == 1;
        }
    }

    /* Sección: registro del estudiante */
    @Override
    public Estudiante registrarEstudiante(Usuario usuario,
            Estudiante estudiante) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);
            try {
                int idUsuario = insertarUsuario(conexion, usuario);
                Persona persona = estudiante.obtenerPersona();
                persona.establecerIdUsuario(idUsuario);
                int idPersona = insertarPersona(conexion, persona);
                persona.establecerIdPersona(idPersona);
                int idEstudiante = insertarEstudiante(conexion, idPersona, estudiante);

                conexion.commit();

                usuario.establecerIdUsuario(idUsuario);
                usuario.establecerPersona(persona);
                estudiante.establecerIdEstudiante(idEstudiante);
                return estudiante;
            } catch (SQLException excepcion) {
                conexion.rollback();
                throw excepcion;
            }
        }
    }

    @Override
    public boolean verificarSiExisteMatricula(String matricula) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_EXISTE_MATRICULA)) {

            consulta.setString(1, matricula);

            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }

    /* Sección: pasos del registro
       Usan la conexion de la transaccion para que todo se guarde o nada */

    private int insertarUsuario(Connection conexion, Usuario usuario) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_REGISTRAR_USUARIO, Statement.RETURN_GENERATED_KEYS)) {
            consulta.setString(1, usuario.obtenerNombreUsuario());
            consulta.setString(2, usuario.obtenerContrasenia());
            consulta.setString(3, usuario.obtenerRol().name());
            consulta.setBoolean(4, usuario.obtenerEstaActivo());
            consulta.executeUpdate();
            return obtenerIdGenerado(consulta);
        }
    }

    private int insertarPersona(Connection conexion, Persona persona) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_REGISTRAR_PERSONA, Statement.RETURN_GENERATED_KEYS)) {
            consulta.setInt(1, persona.obtenerIdUsuario());
            consulta.setString(2, persona.obtenerNombre());
            consulta.setString(3, persona.obtenerApellidoPaterno());
            consulta.setString(4, persona.obtenerApellidoMaterno());
            consulta.executeUpdate();
            return obtenerIdGenerado(consulta);
        }
    }

    private int insertarEstudiante(Connection conexion, int idPersona, Estudiante estudiante)
            throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(
                CONSULTA_REGISTRAR_ESTUDIANTE, Statement.RETURN_GENERATED_KEYS)) {
            consulta.setInt(1, idPersona);
            consulta.setString(2, estudiante.obtenerMatricula());
            consulta.setInt(3, estudiante.obtenerAnioResidencia());
            consulta.setDate(4, Date.valueOf(estudiante.obtenerFechaNacimiento()));
            consulta.setString(5, estudiante.obtenerSexo());
            consulta.setString(6, estudiante.obtenerTelefono());
            consulta.executeUpdate();
            return obtenerIdGenerado(consulta);
        }
    }

    private int obtenerIdGenerado(PreparedStatement consulta) throws SQLException {
        try (ResultSet llaves = consulta.getGeneratedKeys()) {
            if (llaves.next()) {
                return llaves.getInt(1);
            }
            throw new SQLException("No se obtuvo el id generado");
        }
    }

    /* Sección: conversion de cada fila del resultado a su entidad */

    static Estudiante mapearEstudiante(ResultSet resultado) throws SQLException {
        Estudiante estudiante = new Estudiante();
        estudiante.establecerIdEstudiante(resultado.getInt("idEstudiante"));
        estudiante.establecerPersona(mapearPersona(resultado));
        estudiante.establecerMatricula(resultado.getString("matricula"));
        estudiante.establecerAnioResidencia(resultado.getInt("anioResidencia"));
        Date fechaNacimiento = resultado.getDate("fechaNacimiento");
        if (fechaNacimiento != null) {
            estudiante.establecerFechaNacimiento(fechaNacimiento.toLocalDate());
        }
        estudiante.establecerSexo(resultado.getString("sexo"));
        estudiante.establecerTelefono(resultado.getString("telefono"));
        estudiante.establecerTutor(mapearTutor(resultado));
        estudiante.establecerArea(mapearArea(resultado));
        return estudiante;
    }

    // Se regresa null porque el estudiante puede no tener un area asignada todavia
    private static Area mapearArea(ResultSet resultado) throws SQLException {
        int idArea = resultado.getInt("idArea");
        if (resultado.wasNull()) {
            return null;
        }
        Area area = new Area();
        area.establecerIdArea(idArea);
        area.establecerNombre(resultado.getString("nombreArea"));
        area.establecerDescripcion(resultado.getString("descripcionArea"));
        return area;
    }

    private static Persona mapearPersona(ResultSet resultado) throws SQLException {
        Persona persona = new Persona();
        persona.establecerIdPersona(resultado.getInt("idPersona"));
        persona.establecerIdUsuario(resultado.getInt("idUsuario"));
        persona.establecerNombre(resultado.getString("nombre"));
        persona.establecerApellidoPaterno(resultado.getString("apellidoPaterno"));
        persona.establecerApellidoMaterno(resultado.getString("apellidoMaterno"));
        return persona;
    }

    private static Tutor mapearTutor(ResultSet resultado) throws SQLException {
        int idTutor = resultado.getInt("idTutor");
        if (resultado.wasNull()) {
            return null;
        }
        Tutor tutor = new Tutor();
        tutor.establecerIdTutor(idTutor);
        tutor.establecerNombre(resultado.getString("nombreTutor"));
        tutor.establecerApellidoPaterno(resultado.getString("apellidoPaternoTutor"));
        tutor.establecerApellidoMaterno(resultado.getString("apellidoMaternoTutor"));
        tutor.establecerEspecialidad(resultado.getString("especialidad"));
        return tutor;
    }
}
