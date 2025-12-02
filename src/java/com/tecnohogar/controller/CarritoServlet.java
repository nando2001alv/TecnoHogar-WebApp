package com.tecnohogar.controller;

import com.google.gson.Gson;
import com.tecnohogar.model.ItemCarrito;
import com.tecnohogar.model.Producto;
import com.tecnohogar.dao.ProductoDAO;
import com.tecnohogar.dao.impl.ProductoDAOImpl;
import com.tecnohogar.util.RespuestaJSON;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/CarritoServlet")
public class CarritoServlet extends HttpServlet {

    private ProductoDAO productoDAO = new ProductoDAOImpl();
    private static final BigDecimal IGV_RATE = new BigDecimal("0.18");

    @SuppressWarnings("unchecked")
    private Map<Integer, ItemCarrito> obtenerCarrito(HttpSession session) {
        Map<Integer, ItemCarrito> cart = (Map<Integer, ItemCarrito>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        RespuestaJSON r;
        
        if (session == null) { 
            r = RespuestaJSON.error("no_sesion"); 
            write(resp, r); 
            return; 
        }
        
        Map<Integer, ItemCarrito> cart = obtenerCarrito(session);
        BigDecimal subtotal = BigDecimal.ZERO;
        
        for (ItemCarrito item : cart.values()) {
            subtotal = subtotal.add(item.getSubtotal());
        }
        
        BigDecimal igv = subtotal.multiply(IGV_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(igv).setScale(2, RoundingMode.HALF_UP);
        
        r = RespuestaJSON.ok("carrito");
        r.addData("items", new ArrayList<>(cart.values()));
        r.addData("subtotal", subtotal);
        r.addData("igv", igv);
        r.addData("total", total);
        write(resp, r);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String action = req.getParameter("action");
        HttpSession session = req.getSession(true);
        RespuestaJSON r;
        
        try {
            switch (action) {
                case "add":
                    r = handleAdd(req, session);
                    break;
                case "remove":
                    r = handleRemove(req, session);
                    break;
                case "clear":
                    session.removeAttribute("cart");
                    r = RespuestaJSON.ok("Carrito vaciado");
                    break;
                default:
                    r = RespuestaJSON.error("Acción no reconocida");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            r = RespuestaJSON.error("Error en carrito: " + ex.getMessage());
        }
        write(resp, r);
    }

    private RespuestaJSON handleAdd(HttpServletRequest req, HttpSession session) throws SQLException {
        String productoIdStr = req.getParameter("productoId");
        String cantidadStr = req.getParameter("cantidad");
        
        if (productoIdStr == null || cantidadStr == null) {
            return RespuestaJSON.error("Parámetros obligatorios faltantes");
        }
        
        int productoId = Integer.parseInt(productoIdStr);
        int cantidad = Integer.parseInt(cantidadStr);
        
        if (cantidad <= 0) {
            return RespuestaJSON.error("Cantidad debe ser mayor a 0");
        }
        
        Producto producto = productoDAO.obtenerPorId(productoId);
        if (producto == null) {
            return RespuestaJSON.error("Producto no encontrado");
        }
        
        if (producto.getStock() < cantidad) {
            return RespuestaJSON.error("Stock insuficiente. Disponible: " + producto.getStock());
        }
        
        Map<Integer, ItemCarrito> cart = obtenerCarrito(session);
        ItemCarrito item = cart.get(productoId);
        
        if (item == null) {
            // Nuevo item en el carrito
            item = new ItemCarrito(
                productoId, 
                producto.getCodigo(), 
                producto.getNombre(), 
                producto.getPrecio(), 
                cantidad,
                producto.getImagenRuta()
            );
            cart.put(productoId, item);
        } else {
            // Actualizar cantidad existente
            int nuevaCantidad = item.getCantidad() + cantidad;
            if (producto.getStock() < nuevaCantidad) {
                return RespuestaJSON.error("Stock insuficiente para la cantidad solicitada. Disponible: " + producto.getStock());
            }
            item.setCantidad(nuevaCantidad);
        }
        
        RespuestaJSON r = RespuestaJSON.ok("Producto agregado al carrito");
        r.addData("itemsCount", cart.size());
        return r;
    }

    private RespuestaJSON handleRemove(HttpServletRequest req, HttpSession session) {
        String productoIdStr = req.getParameter("productoId");
        if (productoIdStr == null) {
            return RespuestaJSON.error("ID de producto requerido");
        }
        
        int productoId = Integer.parseInt(productoIdStr);
        Map<Integer, ItemCarrito> cart = obtenerCarrito(session);
        
        if (cart.containsKey(productoId)) {
            cart.remove(productoId);
            return RespuestaJSON.ok("Producto removido del carrito");
        } else {
            return RespuestaJSON.error("Producto no encontrado en el carrito");
        }
    }

    private void write(HttpServletResponse resp, RespuestaJSON r) throws IOException {
        try (PrintWriter out = resp.getWriter()) { 
            out.print(new Gson().toJson(r)); 
        }
    }
}