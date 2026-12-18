package cl.tienda.model;

import java.time.LocalDate;

public class VideojuegoBase extends ProductoDigital {
    private double tamanoGB;
    private String plataformas;

    public VideojuegoBase(int idProducto, String titulo, double precioBase, LocalDate fechaLanzamiento,
                          Genero genero, Desarrolladora desarrolladora, double tamanoGB, String plataformas) {
        super(idProducto, titulo, precioBase, fechaLanzamiento, genero, desarrolladora);
        this.tamanoGB = tamanoGB;
        this.plataformas = plataformas;
    }

    @Override
    public double calcularPrecioFinal() {

        return Math.round(getPrecioBase() * 1.19);
    }

    @Override
    public String getTipoProducto() {
        return "JUEGO";
    }

    @Override
    public String obtenerDetalleEntrega() {
        return "Descarga digital (" + tamanoGB + " GB) para " + plataformas;
    }

    public double getTamanoGB() { return tamanoGB; }
    public void setTamanoGB(double tamanoGB) { this.tamanoGB = tamanoGB; }

    public String getPlataformas() { return plataformas; }
    public void setPlataformas(String plataformas) { this.plataformas = plataformas; }
}
