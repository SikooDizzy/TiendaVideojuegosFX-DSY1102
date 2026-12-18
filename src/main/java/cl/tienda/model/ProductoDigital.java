package cl.tienda.model;

import java.time.LocalDate;
import java.util.UUID;

public abstract class ProductoDigital implements Descargable {
    private int idProducto;
    private String titulo;
    private double precioBase;
    private LocalDate fechaLanzamiento;
    private Genero genero;
    private Desarrolladora desarrolladora;

    public ProductoDigital(int idProducto, String titulo, double precioBase,
                           LocalDate fechaLanzamiento, Genero genero, Desarrolladora desarrolladora) {
        this.idProducto = idProducto;
        this.titulo = titulo;
        this.precioBase = precioBase;
        this.fechaLanzamiento = fechaLanzamiento;
        this.genero = genero;
        this.desarrolladora = desarrolladora;
    }

    public abstract double calcularPrecioFinal();

    public abstract String getTipoProducto();

    public double calcularDescuento(double porcentaje) {
        return precioBase - (precioBase * (porcentaje / 100.0));
    }

    public double calcularDescuento(double porcentaje, boolean esClienteVip) {
        double descuentoExtra = esClienteVip ? 5.0 : 0.0;
        return precioBase - (precioBase * ((porcentaje + descuentoExtra) / 100.0));
    }

    @Override
    public String generarClaveActivacion() {
        return getTipoProducto().substring(0, 3) + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double precioBase) { this.precioBase = precioBase; }

    public LocalDate getFechaLanzamiento() { return fechaLanzamiento; }
    public void setFechaLanzamiento(LocalDate fechaLanzamiento) { this.fechaLanzamiento = fechaLanzamiento; }

    public Genero getGenero() { return genero; }
    public void setGenero(Genero genero) { this.genero = genero; }

    public Desarrolladora getDesarrolladora() { return desarrolladora; }
    public void setDesarrolladora(Desarrolladora desarrolladora) { this.desarrolladora = desarrolladora; }

    public String getNombreGenero() { return genero != null ? genero.getNombre() : ""; }
    public String getNombreDesarrolladora() { return desarrolladora != null ? desarrolladora.getNombre() : ""; }
}
