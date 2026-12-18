package cl.tienda.dao;

import cl.tienda.exception.PersistenciaException;
import cl.tienda.model.*;
import cl.tienda.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl implements IProductoDAO {

    @Override
    public List<ProductoDigital> listarTodos() throws PersistenciaException {
        List<ProductoDigital> lista = new ArrayList<>();
        String sql = "SELECT p.*, g.nombre AS genero_nombre, d.nombre AS dev_nombre, d.pais AS dev_pais " +
                     "FROM PRODUCTO_DIGITAL p " +
                     "JOIN GENERO g ON p.id_genero = g.id_genero " +
                     "JOIN DESARROLLADORA d ON p.id_desarrolladora = d.id_desarrolladora " +
                     "ORDER BY p.id_producto DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar productos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public boolean guardar(ProductoDigital p) throws PersistenciaException {
        String sql = "INSERT INTO PRODUCTO_DIGITAL (titulo, precio_base, fecha_lanzamiento, tipo_producto, " +
                     "id_genero, id_desarrolladora, tamano_gb, plataformas, tipo_contenido, duracion_meses) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParametrosProducto(ps, p);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean actualizar(ProductoDigital p) throws PersistenciaException {
        String sql = "UPDATE PRODUCTO_DIGITAL SET titulo=?, precio_base=?, fecha_lanzamiento=?, tipo_producto=?, " +
                     "id_genero=?, id_desarrolladora=?, tamano_gb=?, plataformas=?, tipo_contenido=?, duracion_meses=? " +
                     "WHERE id_producto=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParametrosProducto(ps, p);
            ps.setInt(11, p.getIdProducto());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(int idProducto) throws PersistenciaException {
        String sql = "DELETE FROM PRODUCTO_DIGITAL WHERE id_producto = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idProducto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Genero> listarGeneros() throws PersistenciaException {
        List<Genero> lista = new ArrayList<>();
        String sql = "SELECT id_genero, nombre FROM GENERO ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Genero(rs.getInt("id_genero"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al cargar géneros: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public List<Desarrolladora> listarDesarrolladoras() throws PersistenciaException {
        List<Desarrolladora> lista = new ArrayList<>();
        String sql = "SELECT id_desarrolladora, nombre, pais FROM DESARROLLADORA ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Desarrolladora(rs.getInt("id_desarrolladora"), rs.getString("nombre"), rs.getString("pais")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al cargar desarrolladoras: " + e.getMessage(), e);
        }
        return lista;
    }

    private void setParametrosProducto(PreparedStatement ps, ProductoDigital p) throws SQLException {
        ps.setString(1, p.getTitulo());
        ps.setDouble(2, p.getPrecioBase());
        ps.setDate(3, Date.valueOf(p.getFechaLanzamiento()));
        ps.setString(4, p.getTipoProducto());
        ps.setInt(5, p.getGenero().getIdGenero());
        ps.setInt(6, p.getDesarrolladora().getIdDesarrolladora());

        if (p instanceof VideojuegoBase v) {
            ps.setDouble(7, v.getTamanoGB());
            ps.setString(8, v.getPlataformas());
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.INTEGER);
        } else if (p instanceof DLC d) {
            ps.setNull(7, Types.DECIMAL);
            ps.setNull(8, Types.VARCHAR);
            ps.setString(9, d.getTipoContenido());
            ps.setNull(10, Types.INTEGER);
        } else if (p instanceof Suscripcion s) {
            ps.setNull(7, Types.DECIMAL);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.VARCHAR);
            ps.setInt(10, s.getDuracionMeses());
        }
    }

    private ProductoDigital mapearProducto(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_producto");
        String titulo = rs.getString("titulo");
        double precioBase = rs.getDouble("precio_base");
        LocalDate fecha = rs.getDate("fecha_lanzamiento").toLocalDate();
        String tipo = rs.getString("tipo_producto");

        Genero genero = new Genero(rs.getInt("id_genero"), rs.getString("genero_nombre"));
        Desarrolladora dev = new Desarrolladora(rs.getInt("id_desarrolladora"), rs.getString("dev_nombre"), rs.getString("dev_pais"));

        return switch (tipo) {
            case "DLC" -> new DLC(id, titulo, precioBase, fecha, genero, dev, rs.getString("tipo_contenido"));
            case "SUSCRIPCION" -> new Suscripcion(id, titulo, precioBase, fecha, genero, dev, rs.getInt("duracion_meses"));
            default -> new VideojuegoBase(id, titulo, precioBase, fecha, genero, dev, rs.getDouble("tamano_gb"), rs.getString("plataformas"));
        };
    }
}
