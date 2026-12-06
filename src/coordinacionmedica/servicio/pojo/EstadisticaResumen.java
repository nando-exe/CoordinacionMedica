/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coordinacionmedica.servicio.pojo;

/**
 * POJO para mostrar un renglon de estadisticas en tabla y grafica (CU-15).
 *
 * @author Mgg12
 */
public class EstadisticaResumen {

    private String categoria;
    private int total;
    private String detalle;

    public EstadisticaResumen() {
    }

    public EstadisticaResumen(String categoria, int total, String detalle) {
        this.categoria = categoria;
        this.total = total;
        this.detalle = detalle;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }
}
