package com.tecnohogar.controller;

import com.google.gson.Gson;
import com.tecnohogar.dao.ProductoDAO;
import com.tecnohogar.dao.impl.ProductoDAOImpl;
import com.tecnohogar.model.Producto;
import com.tecnohogar.model.Administrador; 
import com.tecnohogar.util.RespuestaJSON;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/ProductoServlet")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,      // 1 MB
    maxFileSize = 5 * 1024 * 1024,        // 5 MB
    maxRequestSize = 10 * 1024 * 1024     // 10 MB
)
public class ProductoServlet extends HttpServlet {

    private ProductoDAO productoDAO = new ProductoDAOImpl();
    private static final long MAX_FILE_SIZE = 5L * 1024L * 1024L; // 5MB
    
    // **SOLUCIÓN GLASSFISH: Ruta externa para uploads**
    private String getUploadsPath() {
        // Opción 1: Directorio dentro del proyecto (para desarrollo)
        String projectPath = System.getProperty("user.dir");
        String uploadsPath = projectPath + File.separator + "web" + File.separator + "uploads";
        
        // Opción 2: Directorio en el filesystem (para producción)
        String externalPath = System.getProperty("user.home") + File.separator + "tecnohogar_uploads";
        
        File uploadsDir = new File(uploadsPath);
        if (!uploadsDir.exists()) {
            uploadsDir.mkdirs();
        }
        
        System.out.println("📁 Ruta de uploads: " + uploadsPath);
        return uploadsPath;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        RespuestaJSON r;
        try {
            List<Producto> lista = productoDAO.listarTodos();
            r = RespuestaJSON.ok("lista products");
            r.addData("productos", lista);
            resp.getWriter().print(new Gson().toJson(r));
        } catch (SQLException ex) {
            ex.printStackTrace();
            r = RespuestaJSON.error("Error al listar productos: " + ex.getMessage());
            resp.getWriter().print(new Gson().toJson(r));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Configurar codificación ANTES de cualquier operación
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        
        // Validar sesión admin
        HttpSession session = req.getSession(false);
        RespuestaJSON r;
        Administrador admin = null;
        
        if (session == null || (admin = (Administrador) session.getAttribute("admin")) == null) {
            r = RespuestaJSON.error("no_sesion");
            resp.getWriter().print(new Gson().toJson(r));
            return;
        }

        String action = req.getParameter("action");
        if (action == null) action = "";

        try {
            switch (action) {
                case "create":
                    r = handleCreate(req);
                    break;
                case "update":
                    r = handleUpdate(req);
                    break;
                case "delete":
                    r = handleDelete(req);
                    break;
                default:
                    r = RespuestaJSON.error("Acción no reconocida");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            r = RespuestaJSON.error("Error en operación: " + ex.getMessage());
        }
        resp.getWriter().print(new Gson().toJson(r));
    }

    private RespuestaJSON handleCreate(HttpServletRequest req) throws IOException, ServletException, SQLException {
        System.out.println("=== INICIANDO handleCreate ===");
        
        String codigo = req.getParameter("codigo");
        String nombre = req.getParameter("nombre");
        String descripcion = req.getParameter("descripcion");
        String precioStr = req.getParameter("precio");
        String stockStr = req.getParameter("stock");

        // Debug de parámetros recibidos
        System.out.println("Parámetros recibidos - codigo: " + codigo + ", nombre: " + nombre + 
                          ", precio: " + precioStr + ", stock: " + stockStr);

        // validaciones básicas servidor
        if (codigo == null || codigo.trim().isEmpty() ||
            nombre == null || nombre.trim().isEmpty() ||
            precioStr == null || precioStr.trim().isEmpty() ||
            stockStr == null || stockStr.trim().isEmpty()) {
            return RespuestaJSON.error("Campos obligatorios incompletos.");
        }

        BigDecimal precio;
        int stock;
        try {
            precio = new BigDecimal(precioStr);
            stock = Integer.parseInt(stockStr);
            if (precio.compareTo(BigDecimal.ZERO) < 0) return RespuestaJSON.error("Precio no puede ser negativo.");
            if (stock < 0) return RespuestaJSON.error("Stock no puede ser negativo.");
        } catch (NumberFormatException ex) {
            return RespuestaJSON.error("Precio o stock con formato inválido.");
        }

        // **SOLUCIÓN DEFINITIVA PARA GLASSFISH**
        String imagenRuta = null;
        
        try {
            Part filePart = req.getPart("imagen");
            System.out.println("📤 FilePart recibido: " + (filePart != null));
            
            if (filePart != null && filePart.getSize() > 0) {
                String submittedFileName = filePart.getSubmittedFileName();
                System.out.println("📄 Nombre archivo: " + submittedFileName);
                System.out.println("📦 Tamaño archivo: " + filePart.getSize() + " bytes");
                
                if (submittedFileName != null && !submittedFileName.trim().isEmpty()) {
                    // validaciones archivo
                    if (filePart.getSize() > MAX_FILE_SIZE) {
                        return RespuestaJSON.error("Imagen excede tamaño máximo 5MB.");
                    }
                    
                    String submitted = Paths.get(submittedFileName).getFileName().toString().toLowerCase();
                    System.out.println("🔍 Verificando extensión: " + submitted);
                    
                    if (!(submitted.endsWith(".png") || submitted.endsWith(".jpg") || submitted.endsWith(".jpeg"))) {
                        return RespuestaJSON.error("Formato de imagen no permitido. Solo PNG/JPG/JPEG.");
                    }
                    
                    // **USAR RUTA EXTERNA PARA GLASSFISH**
                    String uploadsPath = getUploadsPath();
                    File uploadsDir = new File(uploadsPath);
                    
                    // Crear directorio si no existe
                    if (!uploadsDir.exists()) {
                        boolean created = uploadsDir.mkdirs();
                        System.out.println("📁 Directorio creado: " + created + " en " + uploadsPath);
                    }
                    
                    // Verificar permisos
                    if (!uploadsDir.canWrite()) {
                        System.err.println("❌ Sin permisos de escritura en: " + uploadsPath);
                        return RespuestaJSON.error("Error del sistema: no hay permisos para guardar imágenes.");
                    }
                    
                    // Generar nombre único para el archivo
                    String fileExtension = submitted.substring(submitted.lastIndexOf("."));
                    String fileName = codigo + "_" + System.currentTimeMillis() + fileExtension;
                    String savePath = uploadsPath + File.separator + fileName;
                    
                    System.out.println("💾 Guardando en: " + savePath);
                    
                    // Guardar archivo usando streams
                    try (InputStream input = filePart.getInputStream();
                         FileOutputStream output = new FileOutputStream(savePath)) {
                        
                        byte[] buffer = new byte[1024];
                        int length;
                        while ((length = input.read(buffer)) > 0) {
                            output.write(buffer, 0, length);
                        }
                    }
                    
                    // Verificar que se guardó correctamente
                    File savedFile = new File(savePath);
                    if (savedFile.exists() && savedFile.length() > 0) {
                        // **IMPORTANTE: Ruta relativa para acceso web**
                        imagenRuta = "uploads/" + fileName;
                        System.out.println("✅ Imagen guardada EXITOSAMENTE: " + imagenRuta);
                        System.out.println("📊 Tamaño guardado: " + savedFile.length() + " bytes");
                    } else {
                        System.err.println("❌ ERROR: Archivo no se guardó correctamente");
                    }
                }
            } else {
                System.out.println("ℹ️ No se recibió archivo o archivo vacío");
            }
        } catch (Exception e) {
            System.err.println("❌ ERROR procesando imagen: " + e.getMessage());
            e.printStackTrace();
        }

        // verificar existencia de código
        try {
            if (productoDAO.obtenerPorCodigo(codigo) != null) {
                return RespuestaJSON.error("El código ya existe. Use otro código.");
            }
        } catch (SQLException e) {
            System.err.println("Error verificando código: " + e.getMessage());
            return RespuestaJSON.error("Error del sistema al verificar código.");
        }

        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setPrecio(precio);
        p.setStock(stock);
        p.setImagenRuta(imagenRuta);

        System.out.println("🎯 Producto a guardar - Imagen: " + imagenRuta);
        
        boolean ok = productoDAO.crear(p);
        if (ok) {
            RespuestaJSON r = RespuestaJSON.ok("Producto ingresado correctamente");
            r.addData("producto", p);
            System.out.println("✅ Producto creado en BD exitosamente");
            return r;
        } else {
            return RespuestaJSON.error("No se pudo insertar el producto.");
        }
    }

    private RespuestaJSON handleUpdate(HttpServletRequest req) throws IOException, ServletException, SQLException {
        System.out.println("=== INICIANDO handleUpdate ===");
        
        String codigo = req.getParameter("codigo");
        if (codigo == null || codigo.trim().isEmpty()) {
            return RespuestaJSON.error("Código obligatorio para actualizar.");
        }

        Producto existente = productoDAO.obtenerPorCodigo(codigo);
        if (existente == null) {
            return RespuestaJSON.error("Producto no encontrado.");
        }

        String nombre = req.getParameter("nombre");
        String descripcion = req.getParameter("descripcion");
        String precioStr = req.getParameter("precio");
        String stockStr = req.getParameter("stock");

        BigDecimal precio;
        int stock;
        try {
            precio = new BigDecimal(precioStr);
            stock = Integer.parseInt(stockStr);
            if (precio.compareTo(BigDecimal.ZERO) < 0) return RespuestaJSON.error("Precio no puede ser negativo.");
            if (stock < 0) return RespuestaJSON.error("Stock no puede ser negativo.");
        } catch (Exception ex) {
            return RespuestaJSON.error("Precio o stock con formato inválido.");
        }

        // Procesamiento de imagen para actualización
        String imagenRuta = existente.getImagenRuta();
        try {
            Part filePart = req.getPart("imagen");
            
            if (filePart != null && filePart.getSize() > 0) {
                String submittedFileName = filePart.getSubmittedFileName();
                
                if (submittedFileName != null && !submittedFileName.trim().isEmpty()) {
                    if (filePart.getSize() > MAX_FILE_SIZE) {
                        return RespuestaJSON.error("Imagen excede tamaño máximo 5MB.");
                    }
                    
                    String submitted = Paths.get(submittedFileName).getFileName().toString().toLowerCase();
                    if (!(submitted.endsWith(".png") || submitted.endsWith(".jpg") || submitted.endsWith(".jpeg"))) {
                        return RespuestaJSON.error("Formato de imagen no permitido. Solo PNG/JPG/JPEG.");
                    }
                    
                    String uploadsPath = getUploadsPath();
                    File uploadsDir = new File(uploadsPath);
                    if (!uploadsDir.exists()) {
                        uploadsDir.mkdirs();
                    }
                    
                    String fileExtension = submitted.substring(submitted.lastIndexOf("."));
                    String fileName = codigo + "_" + System.currentTimeMillis() + fileExtension;
                    String savePath = uploadsPath + File.separator + fileName;
                    
                    // Guardar nueva imagen
                    try (InputStream input = filePart.getInputStream();
                         FileOutputStream output = new FileOutputStream(savePath)) {
                        
                        byte[] buffer = new byte[1024];
                        int length;
                        while ((length = input.read(buffer)) > 0) {
                            output.write(buffer, 0, length);
                        }
                    }
                    
                    imagenRuta = "uploads/" + fileName;
                    
                    // borrar archivo anterior si existía
                    if (existente.getImagenRuta() != null) {
                        String oldImagePath = getUploadsPath() + File.separator + 
                                            existente.getImagenRuta().replace("uploads/", "");
                        File old = new File(oldImagePath);
                        if (old.exists()) {
                            old.delete();
                            System.out.println("🗑️ Imagen anterior eliminada");
                        }
                    }
                    
                    System.out.println("✅ Nueva imagen guardada: " + imagenRuta);
                }
            }
        } catch (Exception e) {
            System.err.println("ERROR procesando imagen en update: " + e.getMessage());
        }

        existente.setNombre(nombre);
        existente.setDescripcion(descripcion);
        existente.setPrecio(precio);
        existente.setStock(stock);
        existente.setImagenRuta(imagenRuta);

        boolean ok = productoDAO.actualizar(existente);
        if (ok) {
            RespuestaJSON r = RespuestaJSON.ok("Producto actualizado correctamente");
            r.addData("producto", existente);
            return r;
        } else {
            return RespuestaJSON.error("No se pudo actualizar el producto.");
        }
    }

    private RespuestaJSON handleDelete(HttpServletRequest req) throws SQLException {
        String codigo = req.getParameter("codigo");
        if (codigo == null || codigo.trim().isEmpty()) {
            return RespuestaJSON.error("Código requerido para eliminar.");
        }
        
        Producto existente;
        try {
            existente = productoDAO.obtenerPorCodigo(codigo);
        } catch (SQLException ex) {
            return RespuestaJSON.error("Error buscando producto: " + ex.getMessage());
        }
        
        if (existente == null) {
            return RespuestaJSON.error("Producto no encontrado.");
        }

        boolean ok = productoDAO.eliminarPorCodigo(codigo);
        if (ok) {
            // borrar imagen física si existe
            if (existente.getImagenRuta() != null) {
                try {
                    String imagePath = getUploadsPath() + File.separator + 
                                     existente.getImagenRuta().replace("uploads/", "");
                    File img = new File(imagePath);
                    if (img.exists()) {
                        img.delete();
                        System.out.println("🗑️ Imagen eliminada: " + imagePath);
                    }
                } catch (Exception e) {
                    System.err.println("Error eliminando imagen: " + e.getMessage());
                }
            }
            return RespuestaJSON.ok("Producto eliminado correctamente");
        } else {
            return RespuestaJSON.error("No se pudo eliminar el producto.");
        }
    }
}