package cl.tienda.model;

import java.time.LocalDate;

public class Suscripcion extends ProductoDigital {
    private int duracionMeses;

    public Suscripcion(int idProducto, String titulo, double precioBase, LocalDate fechaLanzamiento,
                       Genero genero, Desarrolladora desarrolladora, int duracionMeses) {
        super(idProducto, titulo, precioBase, fechaLanzamiento, genero, desarrolladora);
        this.duracionMeses = duracionMeses;
    }

    @Override
    public double calcularPrecioFinal() {
        double total = getPrecioBase() * duracionMeses;

        if (duracionMeses >= 3) {
            total *= 0.85;
        }
        return Math.round(total * 1.19);
    }

    @Override
    public String getTipoProducto() {
        return "SUSCRIPCION";
    }

    @Override
    public String obtenerDetalleEntrega() {
        return "Acceso por " + duracionMeses + " mes(es) renovable";
    }

    public int getDuracionMeses() { return duracionMeses; }
    public void setDuracionMeses(int duracionMeses) { this.duracionMeses = duracionMeses; }
}
