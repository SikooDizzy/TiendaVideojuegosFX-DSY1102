package cl.tienda.repository;

import cl.tienda.dao.IProductoDAO;
import cl.tienda.exception.PersistenciaException;
import cl.tienda.model.Desarrolladora;
import cl.tienda.model.Genero;
import cl.tienda.model.ProductoDigital;

import java.util.List;

public class ProductoRepository {
    private final IProductoDAO productoDAO;

    public ProductoRepository(IProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
    }

    public List<ProductoDigital> obtenerTodos() throws PersistenciaException {
        return productoDAO.listarTodos();
    }

    public boolean agregarProducto(ProductoDigital producto) throws PersistenciaException {
        return productoDAO.guardar(producto);
    }

    public boolean actualizarProducto(ProductoDigital producto) throws PersistenciaException {
        return productoDAO.actualizar(producto);
    }

    public boolean eliminarProducto(int idProducto) throws PersistenciaException {
        return productoDAO.eliminar(idProducto);
    }

    public List<Genero> obtenerGeneros() throws PersistenciaException {
        return productoDAO.listarGeneros();
    }

    public List<Desarrolladora> obtenerDesarrolladoras() throws PersistenciaException {
        return productoDAO.listarDesarrolladoras();
    }
}
