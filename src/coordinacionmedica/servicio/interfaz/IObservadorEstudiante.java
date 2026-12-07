package coordinacionmedica.servicio.interfaz;

import coordinacionmedica.servicio.entidad.Estudiante;

/**
 * @author andre
 */
public interface IObservadorEstudiante {
    /* Sección: aviso de estudiante registrado */
    public void obtenerResultadosEstudiante(Estudiante estudiante);
}
