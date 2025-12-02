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
import java.util.regex.Pattern;

@WebServlet("/RegistroAdministradorServlet")
public class RegistroAdministradorServlet extends HttpServlet {

    private AdministradorDAO adminDAO = new AdministradorDAOImpl();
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

        // Validaciones servidor
        if (nombres == null || nombres.trim().isEmpty() ||
            apellidos == null || apellidos.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            repetir == null || repetir.trim().isEmpty()) {

            r = RespuestaJSON.error("Todos los campos son obligatorios.");
            writeJson(resp, r); return;
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            r = RespuestaJSON.error("Formato de correo inválido.");
            writeJson(resp, r); return;
        }

        if (!password.equals(repetir)) {
            r = RespuestaJSON.error("Las contraseñas no coinciden.");
            writeJson(resp, r); return;
        }

        if (password.length() < 6) {
            r = RespuestaJSON.error("La contraseña debe tener al menos 6 caracteres.");
            writeJson(resp, r); return;
        }

        try {
            if (adminDAO.existeEmail(email)) {
                r = RespuestaJSON.error("El correo ya está registrado.");
                writeJson(resp, r); return;
            }

            Administrador admin = new Administrador(nombres.trim(), apellidos.trim(), email.trim(), password);
            boolean ok = adminDAO.registrar(admin);
            if (ok) {
                r = RespuestaJSON.ok("registro exitoso");
            } else {
                r = RespuestaJSON.error("No se pudo registrar. Intente nuevamente.");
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
