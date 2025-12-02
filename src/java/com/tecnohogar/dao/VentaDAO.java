package com.tecnohogar.dao;

import com.tecnohogar.model.ItemCarrito;
import com.tecnohogar.model.Venta;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public interface VentaDAO {

    int registrarVenta(int clienteId, BigDecimal subtotal, BigDecimal igv,
                       BigDecimal total, List<ItemCarrito> items) throws SQLException;

    List<Venta> listarVentasPorCliente(int clienteId) throws SQLException;  // ← NUEVO
}
