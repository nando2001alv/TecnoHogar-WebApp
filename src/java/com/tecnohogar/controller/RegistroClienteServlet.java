package com.tecnohogar.controller;

import com.google.gson.Gson;
import com.tecnohogar.dao.ClienteDAO;
import com.tecnohogar.dao.impl.ClienteDAOImpl;
import com.tecnohogar.model.Cliente;
import com.tecnohogar.util.RespuestaJSON;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.regex.Pattern;

@WebServlet("/RegistroClienteServlet")
public class RegistroClienteServlet extends HttpServlet {
    private ClienteDAO clienteDAO = new ClienteDAOImpl();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String nombres = req.getParameter("nombres");
        String apellidos = req.getParameter("apellidos");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String repetir = req.getParameter("repetir");

        RespuestaJSON r;
        if (nombres==null || nombres.trim().isEmpty() ||
            email==null || email.trim().isEmpty() ||
            password==null || password.trim().isEmpty() ||
            repetir==null || repetir.trim().isEmpty()) {
            r = RespuestaJSON.error("Todos los campos obligatorios.");
            write(resp, r); return;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) { r = RespuestaJSON.error("Email inválido."); write(resp, r); return; }
        if (!password.equals(repetir)) { r = RespuestaJSON.error("Contraseñas no coinciden."); write(resp, r); return; }
        if (password.length() < 6) { r = RespuestaJSON.error("La contraseña debe tener 6 caracteres mínimo."); write(resp, r); return; }

        try {
            if (clienteDAO.existeEmail(email)) { r = RespuestaJSON.error("El correo ya está registrado."); write(resp, r); return; }
            Cliente c = new Cliente(nombres.trim(), apellidos==null? "": apellidos.trim(), email.trim(), password);
            boolean ok = clienteDAO.registrar(c);
            if (ok) r = RespuestaJSON.ok("registro exitoso");
            else r = RespuestaJSON.error("No se pudo registrar. Intente luego.");
            write(resp, r);
        } catch (SQLException ex) {
            ex.printStackTrace();
            r = RespuestaJSON.error("Error servidor: " + ex.getMessage());
            write(resp, r);
        }
    }

    private void write(HttpServletResponse resp, RespuestaJSON r) throws IOException {
        try (PrintWriter out = resp.getWriter()) { out.print(new Gson().toJson(r)); }
    }
}
