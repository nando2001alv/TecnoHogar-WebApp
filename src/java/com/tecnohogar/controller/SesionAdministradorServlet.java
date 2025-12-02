package com.tecnohogar.controller;

import com.google.gson.Gson;
import com.tecnohogar.model.Administrador;
import com.tecnohogar.util.RespuestaJSON;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/SesionAdministradorServlet")
public class SesionAdministradorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        RespuestaJSON r;
        if (session == null) {
            r = RespuestaJSON.error("sin_sesion");
            writeJson(resp, r);
            return;
        }
        Administrador admin = (Administrador) session.getAttribute("admin");
        if (admin == null) {
            r = RespuestaJSON.error("sin_sesion");
        } else {
            r = RespuestaJSON.ok("sesion_activa");
            r.addData("nombres", admin.getNombres());
            r.addData("apellidos", admin.getApellidos());
            r.addData("email", admin.getEmail());
        }
        writeJson(resp, r);
    }

    private void writeJson(HttpServletResponse resp, RespuestaJSON r) throws IOException {
        String json = new Gson().toJson(r);
        try (PrintWriter out = resp.getWriter()) { out.print(json); }
    }
}
