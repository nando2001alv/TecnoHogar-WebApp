package com.tecnohogar.controller;

import com.google.gson.Gson;
import com.tecnohogar.dao.AdministradorDAO;
import com.tecnohogar.dao.impl.AdministradorDAOImpl;
import com.tecnohogar.model.Administrador;
import com.tecnohogar.util.RespuestaJSON;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

@WebServlet("/LoginAdministradorServlet")
public class LoginAdministradorServlet extends HttpServlet {

    private AdministradorDAO adminDAO = new AdministradorDAOImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        RespuestaJSON r;

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            r = RespuestaJSON.error("Correo y contraseña son obligatorios.");
            writeJson(resp, r); return;
        }

        try {
            Administrador admin = adminDAO.validarLogin(email.trim(), password);
            if (admin != null) {
                // Crear sesión
                HttpSession session = req.getSession(true);
                session.setAttribute("admin", admin); // guardamos el bean completo
                session.setMaxInactiveInterval(30 * 60); // 30 minutos
                r = RespuestaJSON.ok("login exitoso");
                r.addData("nombres", admin.getNombres());
                r.addData("apellidos", admin.getApellidos());
            } else {
                r = RespuestaJSON.error("Credenciales inválidas.");
            }
            writeJson(resp, r);
        } catch (SQLException ex) {
            ex.printStackTrace();
            r = RespuestaJSON.error("Error en el servidor: " + ex.getMessage());
            writeJson(resp, r);
        }
    }

    private void writeJson(HttpServletResponse resp, RespuestaJSON r) throws IOException {
        String json = new Gson().toJson(r);
        try (PrintWriter out = resp.getWriter()) { out.print(json); }
    }
}
