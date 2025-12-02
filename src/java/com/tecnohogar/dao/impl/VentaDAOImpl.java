package com.tecnohogar.dao.impl;

import com.tecnohogar.dao.VentaDAO;
import com.tecnohogar.model.ItemCarrito;
import com.tecnohogar.model.Venta;
import com.tecnohogar.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class VentaDAOImpl implements VentaDAO {

    @Override
    public int registrarVenta(int clienteId, BigDecimal subtotal, BigDecimal igv,
                              BigDecimal total, List<ItemCarrito> items) throws SQLException {

        String insertVenta = "INSERT INTO venta (cliente_id, subtotal, igv, total) VALUES (?,?,?,?)";

        String insertDetalle =
                "INSERT INTO venta_detalle " +
                "(venta_id, producto_id, codigo_producto, nombre_producto, cantidad, precio_unitario, subtotal_item) " +
                "VALUES (?,?,?,?,?,?,?)";

        String updateStock = "UPDATE producto SET stock = stock - ? WHERE id = ? AND stock >= ?";

        Connection con = null;

        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);

            int ventaId;

            // Insertar venta
            try (PreparedStatement psVenta =
                         con.prepareStatement(insertVenta, Statement.RETURN_GENERATED_KEYS)) {

                psVenta.setInt(1, clienteId);
                psVenta.setBigDecimal(2, subtotal);
                psVenta.setBigDecimal(3, igv);
                psVenta.setBigDecimal(4, total);
                psVenta.executeUpdate();

                try (ResultSet rs = psVenta.getGeneratedKeys()) {
                    if (rs.next()) {
                        ventaId = rs.getInt(1);
                    } else {
                        throw new SQLException("No se pudo obtener el ID de la venta");
                    }
                }
            }

            // Insertar detalles y actualización de stock
            try (PreparedStatement psDetalle = con.prepareStatement(insertDetalle);
                 PreparedStatement psUpdate = con.prepareStatement(updateStock)) {

                for (ItemCarrito item : items) {

                    // Detalle
                    psDetalle.setInt(1, ventaId);
                    psDetalle.setInt(2, item.getProductoId());
                    psDetalle.setString(3, item.getCodigo());
                    psDetalle.setString(4, item.getNombre());
                    psDetalle.setInt(5, item.getCantidad());
                    psDetalle.setBigDecimal(6, item.getPrecioUnitario());
                    psDetalle.setBigDecimal(7, item.getSubtotal());
                    psDetalle.addBatch();

                    // Stock
                    psUpdate.setInt(1, item.getCantidad());
                    psUpdate.setInt(2, item.getProductoId());
                    psUpdate.setInt(3, item.getCantidad());
                    psUpdate.addBatch();
                }

                psDetalle.executeBatch();
                int[] stockUpdates = psUpdate.executeBatch();

                // Validar stock
                for (int r : stockUpdates) {
                    if (r == 0) {
                        throw new SQLException("Stock insuficiente para algún producto");
                    }
                }
            }

            con.commit();
            return ventaId;

        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;

        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    // --- NUEVO MÉTODO --------------------------------------

    @Override
    public List<Venta> listarVentasPorCliente(int clienteId) throws SQLException {

        String sql =
                "SELECT id, cliente_id, fecha, subtotal, igv, total " +
                "FROM venta " +
                "WHERE cliente_id = ? " +
                "ORDER BY fecha DESC";

        List<Venta> lista = new ArrayList<>();

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, clienteId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Venta v = new Venta();
                    v.setId(rs.getInt("id"));
                    v.setClienteId(rs.getInt("cliente_id"));
                    v.setFecha(rs.getTimestamp("fecha"));
                    v.setSubtotal(rs.getBigDecimal("subtotal"));
                    v.setIgv(rs.getBigDecimal("igv"));
                    v.setTotal(rs.getBigDecimal("total"));
                    lista.add(v);
                }
            }
        }

        return lista;
    }
}
