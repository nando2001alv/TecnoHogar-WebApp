package com.tecnohogar.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;

@WebServlet("/DescargarBoletaServlet")
public class DescargarBoletaServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String ventaIdStr = request.getParameter("ventaId");
        if (ventaIdStr == null || ventaIdStr.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de venta requerido");
            return;
        }
        
        int ventaId = Integer.parseInt(ventaIdStr);
        HttpSession session = request.getSession(false);
        
        if (session == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Sesión no válida");
            return;
        }
        
        // Buscar PDF en sesión
        byte[] pdfBytes = (byte[]) session.getAttribute("boleta_pdf_" + ventaId);
        
        if (pdfBytes == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Boleta no disponible");
            return;
        }
        
        // Configurar respuesta para descarga
        response.setContentType("application/pdf");
        response.setContentLength(pdfBytes.length);
        response.setHeader("Content-Disposition", "inline; filename=\"boleta_" + ventaId + ".pdf\"");
        
        // Enviar PDF
        try (OutputStream out = response.getOutputStream()) {
            out.write(pdfBytes);
            out.flush();
            System.out.println("✅ Boleta descargada - Venta ID: " + ventaId);
            
            // Opcional: limpiar de sesión después de descargar
            session.removeAttribute("boleta_pdf_" + ventaId);
        }
    }
}