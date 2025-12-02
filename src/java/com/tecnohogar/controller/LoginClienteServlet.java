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

@WebServlet("/LoginClienteServlet")
public class LoginClienteServlet extends HttpServlet {
    private ClienteDAO clienteDAO = new ClienteDAOImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        RespuestaJSON r;
        if (email==null || email.trim().isEmpty() || password==null || password.trim().isEmpty()) {
            r = RespuestaJSON.error("Correo y contraseña obligatorios.");
            write(resp, r); return;
        }
        try {
            Cliente c = clienteDAO.validarLogin(email.trim(), password);
            if (c != null) {
                HttpSession session = req.getSession(true);
                session.setAttribute("cliente", c);
                session.setMaxInactiveInterval(30*60);
                r = RespuestaJSON.ok("login exitoso");
                r.addData("nombres", c.getNombres());
                r.addData("apellidos", c.getApellidos());
            } else {
                r = RespuestaJSON.error("Credenciales inválidas.");
            }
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
