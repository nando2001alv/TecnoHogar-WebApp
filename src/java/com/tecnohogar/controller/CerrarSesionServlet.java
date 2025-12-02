package com.tecnohogar.controller;

import com.google.gson.Gson;
import com.tecnohogar.util.RespuestaJSON;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/CerrarSesionServlet")
public class CerrarSesionServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        
        if (session != null) {
            // Limpiar todos los atributos de sesión
            session.removeAttribute("admin");
            session.removeAttribute("cliente");
            session.removeAttribute("cart");
            session.invalidate();
        }
        
        RespuestaJSON r = RespuestaJSON.ok("Sesión cerrada correctamente");
        try (PrintWriter out = resp.getWriter()) {
            out.print(new Gson().toJson(r));
        }
    }
}