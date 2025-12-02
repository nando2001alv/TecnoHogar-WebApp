package com.tecnohogar.controller;

import com.google.gson.Gson;
import com.tecnohogar.model.Cliente;
import com.tecnohogar.util.RespuestaJSON;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/SesionClienteServlet")
public class SesionClienteServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        RespuestaJSON r;
        
        if (session == null) {
            r = RespuestaJSON.error("no_sesion");
        } else {
            Cliente cliente = (Cliente) session.getAttribute("cliente");
            if (cliente == null) {
                r = RespuestaJSON.error("no_sesion_cliente");
            } else {
                r = RespuestaJSON.ok("sesion_activa");
                r.addData("nombres", cliente.getNombres());
                r.addData("apellidos", cliente.getApellidos());
                r.addData("email", cliente.getEmail());
            }
        }
        
        try (PrintWriter out = resp.getWriter()) {
            out.print(new Gson().toJson(r));
        }
    }
}