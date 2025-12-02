package com.tecnohogar.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;

@WebServlet("/uploads/*")
public class ImageServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String filename = request.getPathInfo().substring(1);
        String uploadsPath = System.getProperty("user.dir") + File.separator + "web" + File.separator + "uploads";
        File file = new File(uploadsPath, filename);
        
        System.out.println("🖼️ Solicitando imagen: " + filename);
        System.out.println("📁 Ruta buscada: " + file.getAbsolutePath());
        
        if (!file.exists()) {
            System.err.println("❌ Imagen no encontrada: " + file.getAbsolutePath());
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.setContentType(getServletContext().getMimeType(filename));
        response.setContentLength((int) file.length());

        try (InputStream in = new FileInputStream(file);
             OutputStream out = response.getOutputStream()) {
            
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) > 0) {
                out.write(buffer, 0, bytesRead);
            }
            System.out.println("✅ Imagen servida: " + filename);
        }
    }
}