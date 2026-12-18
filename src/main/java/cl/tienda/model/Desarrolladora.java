package cl.tienda.model;

public class Desarrolladora {
    private int idDesarrolladora;
    private String nombre;
    private String pais;

    public Desarrolladora(int idDesarrolladora, String nombre, String pais) {
        this.idDesarrolladora = idDesarrolladora;
        this.nombre = nombre;
        this.pais = pais;
    }

    public int getIdDesarrolladora() { return idDesarrolladora; }
    public void setIdDesarrolladora(int idDesarrolladora) { this.idDesarrolladora = idDesarrolladora; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }

    @Override
    public String toString() {
        return nombre;
    }
}
