package com.tecnohogar.dao.impl;

import com.tecnohogar.dao.ProductoDAO;
import com.tecnohogar.model.Producto;
import com.tecnohogar.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class ProductoDAOImpl implements ProductoDAO {

    @Override
    public boolean crear(Producto p) throws SQLException {
        String sql = "INSERT INTO producto (codigo, nombre, descripcion, precio, stock, imagen_ruta) VALUES (?,?,?,?,?,?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            ps.setBigDecimal(4, p.getPrecio());
            ps.setInt(5, p.getStock());
            ps.setString(6, p.getImagenRuta());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Producto p) throws SQLException {
        String sql = "UPDATE producto SET nombre=?, descripcion=?, precio=?, stock=?, imagen_ruta=? WHERE codigo=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setBigDecimal(3, p.getPrecio());
            ps.setInt(4, p.getStock());
            ps.setString(5, p.getImagenRuta());
            ps.setString(6, p.getCodigo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminarPorCodigo(String codigo) throws SQLException {
        String sql = "DELETE FROM producto WHERE codigo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Producto obtenerPorId(int id) throws SQLException {
        String sql = "SELECT id, codigo, nombre, descripcion, precio, stock, imagen_ruta FROM producto WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Producto p = new Producto();
                    p.setId(rs.getInt("id"));
                    p.setCodigo(rs.getString("codigo"));
                    p.setNombre(rs.getString("nombre"));
                    p.setDescripcion(rs.getString("descripcion"));
                    p.setPrecio(rs.getBigDecimal("precio"));
                    p.setStock(rs.getInt("stock"));
                    p.setImagenRuta(rs.getString("imagen_ruta"));
                    return p;
                } else return null;
            }
        }
    }

    @Override
    public Producto obtenerPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT id, codigo, nombre, descripcion, precio, stock, imagen_ruta FROM producto WHERE codigo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Producto p = new Producto();
                    p.setId(rs.getInt("id"));
                    p.setCodigo(rs.getString("codigo"));
                    p.setNombre(rs.getString("nombre"));
                    p.setDescripcion(rs.getString("descripcion"));
                    p.setPrecio(rs.getBigDecimal("precio"));
                    p.setStock(rs.getInt("stock"));
                    p.setImagenRuta(rs.getString("imagen_ruta"));
                    return p;
                } else return null;
            }
        }
    }

    @Override
    public List<Producto> listarTodos() throws SQLException {
        String sql = "SELECT id, codigo, nombre, descripcion, precio, stock, imagen_ruta FROM producto ORDER BY id DESC";
        List<Producto> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Producto p = new Producto();
                p.setId(rs.getInt("id"));
                p.setCodigo(rs.getString("codigo"));
                p.setNombre(rs.getString("nombre"));
                p.setDescripcion(rs.getString("descripcion"));
                p.setPrecio(rs.getBigDecimal("precio"));
                p.setStock(rs.getInt("stock"));
                p.setImagenRuta(rs.getString("imagen_ruta"));
                lista.add(p);
            }
        }
        return lista;
    }
}
