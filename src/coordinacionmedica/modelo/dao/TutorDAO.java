package coordinacionmedica.modelo.dao;

import coordinacionmedica.modelo.ConexionBD;
import coordinacionmedica.servicio.interfaz.ITutorRepositorio;
import coordinacionmedica.servicio.entidad.Tutor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author andre
 */
public class TutorDAO implements ITutorRepositorio {

    private static final String CONSULTA_OBTENER_TUTORES =
            "SELECT tutor.idTutor, tutor.nombre, tutor.apellidoPaterno, " +
            "tutor.apellidoMaterno, tutor.especialidad FROM Tutores tutor " +
            "LEFT JOIN Personal personal ON personal.idPersonal = tutor.idPersonal " +
            "LEFT JOIN Personas persona ON persona.idPersona = personal.idPersona " +
            "LEFT JOIN Usuarios usuario ON usuario.idUsuario = persona.idUsuario " +
            "WHERE tutor.idPersonal IS NULL " +
            "OR (personal.rolPersonal = 'TUTOR' AND usuario.estaActivo = 1) " +
            "ORDER BY tutor.nombre, tutor.apellidoPaterno";

    /* Sección: consulta de tutores */
    @Override
    public List<Tutor> obtenerTutores() throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(CONSULTA_OBTENER_TUTORES);
                ResultSet resultado = consulta.executeQuery()) {

            List<Tutor> tutores = new ArrayList<>();
            while (resultado.next()) {
                Tutor tutor = new Tutor();
                tutor.establecerIdTutor(resultado.getInt("idTutor"));
                tutor.establecerNombre(resultado.getString("nombre"));
                tutor.establecerApellidoPaterno(resultado.getString("apellidoPaterno"));
                tutor.establecerApellidoMaterno(resultado.getString("apellidoMaterno"));
                tutor.establecerEspecialidad(resultado.getString("especialidad"));
                tutores.add(tutor);
            }
            return tutores;
        }
    }
}
