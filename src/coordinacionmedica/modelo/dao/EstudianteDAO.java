/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.IEstudianteRepository;
import coordinacionmedica.servicio.pojo.Area;
import coordinacionmedica.servicio.pojo.Estudiante;
import coordinacionmedica.servicio.pojo.Persona;
import coordinacionmedica.servicio.pojo.Tutor;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author andre
 */
public class EstudianteDAO implements IEstudianteRepository{

    static final String SELECT_ESTUDIANTE_COMPLETO =
            "SELECT estudiante.idEstudiante, estudiante.matricula, "
            + "estudiante.anioResidencia, estudiante.fechaNacimiento, estudiante.sexo, "
            + "estudiante.telefono, "
            + "persona.idPersona, persona.idUsuario, persona.nombre, "
            + "persona.apellidoPaterno, persona.apellidoMaterno, "
            + "tutor.idTutor, tutor.nombre AS nombreTutor, "
            + "tutor.apellidoPaterno AS apellidoPaternoTutor, "
            + "tutor.apellidoMaterno AS apellidoMaternoTutor, tutor.especialidad, "
            + "area.idArea, area.nombre AS nombreArea, area.descripcion AS descripcionArea "
            + "FROM Estudiantes estudiante "
            + "INNER JOIN Personas persona ON persona.idPersona = estudiante.idPersona "
            + "LEFT JOIN Tutores tutor ON tutor.idTutor = estudiante.idTutor "
            + "LEFT JOIN AreaEstudiante areaEstudiante "
            + "ON areaEstudiante.idAreaEstudiante = ("
            + "SELECT areaReciente.idAreaEstudiante FROM AreaEstudiante areaReciente "
            + "WHERE areaReciente.idEstudiante = estudiante.idEstudiante "
            + "ORDER BY areaReciente.fechaAsignacion DESC, areaReciente.idAreaEstudiante DESC "
            + "LIMIT 1) "
            + "LEFT JOIN Areas area ON area.idArea = areaEstudiante.idArea ";

    static final String ORDEN_ESTUDIANTE =
            "ORDER BY persona.apellidoPaterno, persona.apellidoMaterno, persona.nombre";

    private static final String CONSULTA_OBTENER_POR_ID =
            SELECT_ESTUDIANTE_COMPLETO
            + "WHERE estudiante.idEstudiante = ?";

    private static final String CONSULTA_OBTENER_POR_ID_PERSONA =
            SELECT_ESTUDIANTE_COMPLETO
            + "WHERE estudiante.idPersona = ?";

    private static final String CONSULTA_BUSCAR =
            SELECT_ESTUDIANTE_COMPLETO
            + "WHERE estudiante.matricula LIKE ? "
            + "OR CONCAT_WS(' ', persona.nombre, persona.apellidoPaterno, "
            + "persona.apellidoMaterno) LIKE ? "
            + ORDEN_ESTUDIANTE;

    private static final String CONSULTA_ASIGNAR_TUTOR =
            "UPDATE Estudiantes SET idTutor = ? "
            + "WHERE idEstudiante = ? AND idTutor IS NULL";

    private static final String CONSULTA_ASIGNAR_AREA =
            "INSERT INTO AreaEstudiante (idArea, idEstudiante) "
            + "SELECT ?, ? FROM DUAL "
            + "WHERE NOT (("
            + "SELECT areaReciente.idArea FROM AreaEstudiante areaReciente "
            + "WHERE areaReciente.idEstudiante = ? "
            + "ORDER BY areaReciente.fechaAsignacion DESC, areaReciente.idAreaEstudiante DESC "
            + "LIMIT 1) <=> ?)";


    @Override
    public Optional<Estudiante> obtenerEstudiante(int idEstudiante) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement consulta = conexion.prepareStatement(CONSULTA_OBTENER_POR_ID)) {

            consulta.setInt(1, idEstudiante);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearEstudiante(resultado));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public Optional<Estudiante> obtenerEstudiantePorIdPersona(int idPersona) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement consulta = conexion.prepareStatement(CONSULTA_OBTENER_POR_ID_PERSONA)) {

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
        String patron = "%" + escaparComodines(criterio.trim()) + "%";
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

    private String escaparComodines(String texto) {
        return texto.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    //Metodos auxiliares para mappear pojos

    static Estudiante mapearEstudiante(ResultSet resultado) throws SQLException {
        Estudiante estudiante = new Estudiante();
        estudiante.setIdEstudiante(resultado.getInt("idEstudiante"));
        estudiante.setPersona(mapearPersona(resultado));
        estudiante.setMatricula(resultado.getString("matricula"));
        estudiante.setAnioResidencia(resultado.getInt("anioResidencia"));
        Date fechaNacimiento = resultado.getDate("fechaNacimiento");
        if (fechaNacimiento != null) {
            estudiante.setFechaNacimiento(fechaNacimiento.toLocalDate());
        }
        estudiante.setSexo(resultado.getString("sexo"));
        estudiante.setTelefono(resultado.getString("telefono"));
        estudiante.setTutor(mapearTutor(resultado));
        estudiante.setArea(mapearArea(resultado));
        return estudiante;
    }

    // Devuelve null si el estudiante no tiene ningun area asignada
    private static Area mapearArea(ResultSet resultado) throws SQLException {
        int idArea = resultado.getInt("idArea");
        if (resultado.wasNull()) {
            return null;
        }
        Area area = new Area();
        area.setIdArea(idArea);
        area.setNombre(resultado.getString("nombreArea"));
        area.setDescripcion(resultado.getString("descripcionArea"));
        return area;
    }

    private static Persona mapearPersona(ResultSet resultado) throws SQLException {
        Persona persona = new Persona();
        persona.setIdPersona(resultado.getInt("idPersona"));
        persona.setIdUsuario(resultado.getInt("idUsuario"));
        persona.setNombre(resultado.getString("nombre"));
        persona.setApellidoPaterno(resultado.getString("apellidoPaterno"));
        persona.setApellidoMaterno(resultado.getString("apellidoMaterno"));
        return persona;
    }

    private static Tutor mapearTutor(ResultSet resultado) throws SQLException {
        int idTutor = resultado.getInt("idTutor");
        if (resultado.wasNull()) {
            return null;
        }
        Tutor tutor = new Tutor();
        tutor.setIdTutor(idTutor);
        tutor.setNombre(resultado.getString("nombreTutor"));
        tutor.setApellidoPaterno(resultado.getString("apellidoPaternoTutor"));
        tutor.setApellidoMaterno(resultado.getString("apellidoMaternoTutor"));
        tutor.setEspecialidad(resultado.getString("especialidad"));
        return tutor;
    }
}
