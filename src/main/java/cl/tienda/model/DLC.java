package cl.tienda.model;

import java.time.LocalDate;

public class DLC extends ProductoDigital {
    private String tipoContenido;

    public DLC(int idProducto, String titulo, double precioBase, LocalDate fechaLanzamiento,
               Genero genero, Desarrolladora desarrolladora, String tipoContenido) {
        super(idProducto, titulo, precioBase, fechaLanzamiento, genero, desarrolladora);
        this.tipoContenido = tipoContenido;
    }

    @Override
    public double calcularPrecioFinal() {

        return Math.round((getPrecioBase() * 0.90) * 1.19);
    }

    @Override
    public String getTipoProducto() {
        return "DLC";
    }

    @Override
    public String obtenerDetalleEntrega() {
        return "Contenido adicional: " + tipoContenido;
    }

    public String getTipoContenido() { return tipoContenido; }
    public void setTipoContenido(String tipoContenido) { this.tipoContenido = tipoContenido; }
}
