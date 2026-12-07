package coordinacionmedica.servicio;

import coordinacionmedica.servicio.entidad.Area;
import coordinacionmedica.servicio.entidad.enumeracion.ResultadoRegistroArea;
import java.sql.SQLException;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * @author Mgg12
 */
public class AreaServicioTest {

    private AreaRepositorioFalso areaRepositorio;
    private AreaServicio areaServicio;

    /* Sección: preparación de cada prueba */
    // Cada prueba empieza sin areas registradas
    @Before
    public void prepararPrueba() {
        areaRepositorio = new AreaRepositorioFalso();
        areaServicio = new AreaServicio(areaRepositorio);
    }

    /* Sección: CU-13 Registrar área */
    @Test
    public void registrarAreaConNombreLaGuarda() throws SQLException {
        Area area = new Area(0, "Urgencias", "Atencion de urgencias");

        ResultadoRegistroArea resultado = areaServicio.registrarArea(area);

        assertEquals(ResultadoRegistroArea.REGISTRADA, resultado);
        assertEquals(1, areaServicio.obtenerAreas().size());
        assertEquals(1, area.obtenerIdArea());
    }

    @Test
    public void registrarAreaSinDescripcionLaGuarda() throws SQLException {
        ResultadoRegistroArea resultado = areaServicio.registrarArea(
                new Area(0, "Pediatria", null));

        assertEquals(ResultadoRegistroArea.REGISTRADA, resultado);
    }

    @Test
    public void registrarAreaSinNombreRegresaNombreVacio() throws SQLException {
        ResultadoRegistroArea resultado = areaServicio.registrarArea(new Area(0, "   ", ""));

        assertEquals(ResultadoRegistroArea.NOMBRE_VACIO, resultado);
        assertEquals(0, areaServicio.obtenerAreas().size());
    }

    @Test
    public void registrarAreaConNombreRepetidoRegresaDuplicado() throws SQLException {
        areaServicio.registrarArea(new Area(0, "Urgencias", ""));

        ResultadoRegistroArea resultado = areaServicio.registrarArea(
                new Area(0, " URGENCIAS ", ""));

        assertEquals(ResultadoRegistroArea.NOMBRE_DUPLICADO, resultado);
        assertEquals(1, areaServicio.obtenerAreas().size());
    }

    @Test
    public void registrarAreaQuitaEspaciosSobrantes() throws SQLException {
        Area area = new Area(0, "  Cirugia  ", " Quirofanos ");

        areaServicio.registrarArea(area);

        assertEquals("Cirugia", area.obtenerNombre());
        assertEquals("Quirofanos", area.obtenerDescripcion());
    }

    @Test(expected = SQLException.class)
    public void registrarAreaSinConexionLanzaExcepcion() throws SQLException {
        areaRepositorio.establecerDebeFallarLaConexion(true);

        areaServicio.registrarArea(new Area(0, "Urgencias", ""));
    }
}
