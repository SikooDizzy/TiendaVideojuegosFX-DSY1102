package cl.tienda.dao;

import cl.tienda.exception.PersistenciaException;
import cl.tienda.model.Desarrolladora;
import cl.tienda.model.Genero;
import cl.tienda.model.ProductoDigital;

import java.util.List;

public interface IProductoDAO {
    List<ProductoDigital> listarTodos() throws PersistenciaException;
    boolean guardar(ProductoDigital producto) throws PersistenciaException;
    boolean actualizar(ProductoDigital producto) throws PersistenciaException;
    boolean eliminar(int idProducto) throws PersistenciaException;
    List<Genero> listarGeneros() throws PersistenciaException;
    List<Desarrolladora> listarDesarrolladoras() throws PersistenciaException;
}
