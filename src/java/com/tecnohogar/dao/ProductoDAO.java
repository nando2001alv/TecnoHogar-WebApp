package com.tecnohogar.dao;

import com.tecnohogar.model.Producto;
import java.sql.SQLException;
import java.util.List;

public interface ProductoDAO {
    boolean crear(Producto p) throws SQLException;
    boolean actualizar(Producto p) throws SQLException;
    boolean eliminarPorCodigo(String codigo) throws SQLException;
    Producto obtenerPorId(int id) throws SQLException;
    Producto obtenerPorCodigo(String codigo) throws SQLException;
    List<Producto> listarTodos() throws SQLException;
}
