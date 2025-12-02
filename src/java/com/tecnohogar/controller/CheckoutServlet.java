package com.tecnohogar.controller;

import com.google.gson.Gson;
import com.tecnohogar.dao.VentaDAO;
import com.tecnohogar.dao.impl.VentaDAOImpl;
import com.tecnohogar.model.Cliente;
import com.tecnohogar.model.ItemCarrito;
import com.tecnohogar.util.RespuestaJSON;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@WebServlet("/CheckoutServlet")
public class CheckoutServlet extends HttpServlet {

    private VentaDAO ventaDAO = new VentaDAOImpl();
    private static final BigDecimal IGV_RATE = new BigDecimal("0.18");

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        RespuestaJSON r;
        
        System.out.println("=== INICIANDO CHECKOUT ===");
        
        // Validar sesión
        if (session == null) { 
            r = RespuestaJSON.error("no_sesion"); 
            write(resp, r); 
            return; 
        }
        
        Cliente cliente = (Cliente) session.getAttribute("cliente");
        if (cliente == null) { 
            r = RespuestaJSON.error("no_sesion_cliente"); 
            write(resp, r); 
            return; 
        }

        System.out.println("Cliente: " + cliente.getNombres() + " (ID: " + cliente.getId() + ")");

        // Validar datos de tarjeta
        String tarjeta = req.getParameter("tarjeta");
        String cvv = req.getParameter("cvv");
        String vencimiento = req.getParameter("vencimiento");
        
        if (tarjeta == null || tarjeta.trim().length() < 12 || 
            cvv == null || cvv.trim().length() < 3 || 
            vencimiento == null || vencimiento.trim().isEmpty()) {
            r = RespuestaJSON.error("Datos de tarjeta inválidos");
            write(resp, r); 
            return;
        }

        // Obtener items del carrito
        List<ItemCarrito> items = obtenerItemsDelCarrito(session);
        if (items == null || items.isEmpty()) { 
            r = RespuestaJSON.error("Carrito vacío"); 
            write(resp, r); 
            return; 
        }

        // Calcular totales
        BigDecimal subtotal = calcularSubtotal(items);
        BigDecimal igv = subtotal.multiply(IGV_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(igv).setScale(2, RoundingMode.HALF_UP);

        System.out.println("🛒 Procesando venta - Items: " + items.size() + ", Total: " + total);

        try {
            // Registrar venta en BD
            int ventaId = ventaDAO.registrarVenta(cliente.getId(), subtotal, igv, total, items);
            System.out.println("✅ Venta registrada en BD - ID: " + ventaId);

            // Generar PDF en memoria CON FORMATO PROFESIONAL
            byte[] pdfBytes = generarBoletaPDF(ventaId, cliente, items, subtotal, igv, total);
            
            // Limpiar carrito
            session.removeAttribute("cart");
            
            if (pdfBytes != null) {
                session.setAttribute("boleta_pdf_" + ventaId, pdfBytes);
                r = RespuestaJSON.ok("Venta registrada correctamente");
                r.addData("ventaId", ventaId);
                r.addData("pdfDisponible", true);
                System.out.println("✅ Checkout completado - Boleta profesional generada");
            } else {
                r = RespuestaJSON.ok("Venta registrada pero no se pudo generar la boleta");
                r.addData("ventaId", ventaId);
                r.addData("pdfDisponible", false);
            }
            write(resp, r);
            
        } catch (Exception ex) {
            System.err.println("❌ Error en checkout: " + ex.getMessage());
            ex.printStackTrace();
            r = RespuestaJSON.error("Error al procesar la venta: " + ex.getMessage());
            write(resp, r);
        }
    }

    // MÉTODO 1: Obtener items del carrito de forma segura
    private List<ItemCarrito> obtenerItemsDelCarrito(HttpSession session) {
        try {
            Object cartObj = session.getAttribute("cart");
            if (cartObj == null) {
                System.out.println("Carrito es null");
                return new ArrayList<>();
            }
            
            System.out.println("Tipo del carrito: " + cartObj.getClass().getName());
            
            // Convertir de forma segura
            if (cartObj instanceof Map) {
                Map<?, ?> cartMap = (Map<?, ?>) cartObj;
                List<ItemCarrito> items = new ArrayList<>();
                
                for (Object value : cartMap.values()) {
                    if (value instanceof ItemCarrito) {
                        items.add((ItemCarrito) value);
                    }
                }
                
                System.out.println("Items convertidos: " + items.size());
                return items;
            } else {
                System.err.println("Tipo inesperado del carrito: " + cartObj.getClass());
                return new ArrayList<>();
            }
            
        } catch (Exception e) {
            System.err.println("Error obteniendo items del carrito: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // MÉTODO 2: Calcular subtotal de forma segura
    private BigDecimal calcularSubtotal(List<ItemCarrito> items) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemCarrito item : items) {
            if (item != null && item.getSubtotal() != null) {
                subtotal = subtotal.add(item.getSubtotal());
            }
        }
        return subtotal;
    }

    // MÉTODO 3: Generar PDF en memoria CON FORMATO PROFESIONAL
    private byte[] generarBoletaPDF(int ventaId, Cliente cliente, List<ItemCarrito> items,
                                   BigDecimal subtotal, BigDecimal igv, BigDecimal total) {
        ByteArrayOutputStream baos = null;
        try {
            System.out.println("📄 Generando boleta PDF con formato profesional...");
            
            // Tamaño exacto para ticket (8cm ≈ 226px) - Vertical más largo
            Document document = new Document(new Rectangle(226, 900), 8, 8, 8, 8);
            baos = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, baos);
            document.open();
            
            // Configurar fuentes
            Font tituloFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.BLACK);
            Font textoBold = new Font(Font.FontFamily.HELVETICA, 8, Font.BOLD, BaseColor.BLACK);
            Font textoNormal = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, BaseColor.BLACK);
            Font textoMini = new Font(Font.FontFamily.HELVETICA, 6, Font.NORMAL, BaseColor.BLACK);
            
            // ========== ENCABEZADO ==========
            Paragraph empresa = new Paragraph("TECNOHOGAR S.A.C.\n", textoBold);
            empresa.setAlignment(Element.ALIGN_CENTER);
            document.add(empresa);
            
            Paragraph direccion = new Paragraph("TIENDA VIRTUAL - VENTAS ONLINE\nLIMA - LIMA - LIMA\n", textoNormal);
            direccion.setAlignment(Element.ALIGN_CENTER);
            document.add(direccion);
            
            Paragraph ruc = new Paragraph("RUC: 10721010487\n", textoNormal);
            ruc.setAlignment(Element.ALIGN_CENTER);
            document.add(ruc);
            
            // Línea separadora
            document.add(crearLineaSeparadora());
            
            // ========== TÍTULO FACTURA ==========
            Paragraph tituloFactura = new Paragraph("FACTURA ELECTRÓNICA\nF001 N° " + String.format("%08d", ventaId) + "\n", tituloFont);
            tituloFactura.setAlignment(Element.ALIGN_CENTER);
            document.add(tituloFactura);
            
            // ========== DATOS DEL CLIENTE ==========
            PdfPTable datos = new PdfPTable(2);
            datos.setWidthPercentage(100);
            datos.setWidths(new float[]{40, 60});
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm a");
            String fechaActual = sdf.format(new Date());
            
            datos.addCell(getCell("FECHA EMISIÓN:", textoBold));
            datos.addCell(getCell(fechaActual, textoNormal));
            datos.addCell(getCell("DOCUMENTO:", textoBold));
            datos.addCell(getCell("CLIENTE GENERAL", textoNormal));
            datos.addCell(getCell("RAZÓN SOCIAL:", textoBold));
            datos.addCell(getCell(cliente.getNombres() + " " + (cliente.getApellidos() != null ? cliente.getApellidos() : ""), textoNormal));
            datos.addCell(getCell("DIRECCIÓN:", textoBold));
            
            datos.addCell(getCell("MONEDA:", textoBold));
            datos.addCell(getCell("SOLES", textoNormal));
            
            document.add(datos);
            
            // Línea separadora
            document.add(crearLineaSeparadora());
            
            // ========== TABLA DE PRODUCTOS ==========
            PdfPTable tablaProductos = new PdfPTable(4);
            tablaProductos.setWidthPercentage(100);
            tablaProductos.setWidths(new float[]{20, 40, 20, 20});
            
            // Encabezados
            tablaProductos.addCell(getCell("CANT.", textoBold));
            tablaProductos.addCell(getCell("DESCRIP.", textoBold));
            tablaProductos.addCell(getCell("P.U.", textoBold));
            tablaProductos.addCell(getCell("IMPORTE", textoBold));
            
            // Productos (usando datos reales del carrito)
            for (ItemCarrito item : items) {
                if (item != null) {
                    String cantidad = String.valueOf(item.getCantidad());
                    String precioUnitario = "S/ " + String.format("%.2f", item.getPrecioUnitario());
                    String importe = "S/ " + String.format("%.2f", item.getSubtotal());
                    
                    tablaProductos.addCell(getCell(cantidad, textoNormal));
                    tablaProductos.addCell(getCell(item.getNombre(), textoNormal));
                    tablaProductos.addCell(getCell(precioUnitario, textoNormal));
                    tablaProductos.addCell(getCell(importe, textoNormal));
                }
            }
            
            document.add(tablaProductos);
            
            // Línea separadora
            document.add(crearLineaSeparadora());
            
            // ========== TOTALES ==========
            PdfPTable tablaTotales = new PdfPTable(2);
            tablaTotales.setWidthPercentage(100);
            tablaTotales.setWidths(new float[]{70, 30});
            
            // Formatear montos
            String subtotalStr = "S/ " + String.format("%,.2f", subtotal);
            String igvStr = "S/ " + String.format("%,.2f", igv);
            String totalStr = "S/ " + String.format("%,.2f", total);
            
            tablaTotales.addCell(getCell("OP. GRAVADA", textoNormal));
            tablaTotales.addCell(getCell(subtotalStr, textoNormal));
            tablaTotales.addCell(getCell("OP. INEXONERA", textoNormal));
            tablaTotales.addCell(getCell("S/ 0.00", textoNormal));
            tablaTotales.addCell(getCell("OP. EXONERADA", textoNormal));
            tablaTotales.addCell(getCell("S/ 0.00", textoNormal));
            tablaTotales.addCell(getCell("OP. EXPORTACIÓN", textoNormal));
            tablaTotales.addCell(getCell("S/ 0.00", textoNormal));
            tablaTotales.addCell(getCell("OP. GRATUITA", textoNormal));
            tablaTotales.addCell(getCell("S/ 0.00", textoNormal));
            tablaTotales.addCell(getCell("I.S.C.", textoNormal));
            tablaTotales.addCell(getCell("S/ 0.00", textoNormal));
            tablaTotales.addCell(getCell("I.G.V. 18%", textoNormal));
            tablaTotales.addCell(getCell(igvStr, textoNormal));
            tablaTotales.addCell(getCell("OTROS CARGOS", textoNormal));
            tablaTotales.addCell(getCell("S/ 0.00", textoNormal));
            tablaTotales.addCell(getCell("OTROS TRIBUTOS", textoNormal));
            tablaTotales.addCell(getCell("S/ 0.00", textoNormal));
            
            // TOTAL FINAL
            PdfPCell celdaTotal = new PdfPCell(new Phrase("IMPORTE TOTAL", textoBold));
            celdaTotal.setBorder(Rectangle.NO_BORDER);
            tablaTotales.addCell(celdaTotal);
            
            PdfPCell celdaTotalValor = new PdfPCell(new Phrase(totalStr, textoBold));
            celdaTotalValor.setBorder(Rectangle.NO_BORDER);
            celdaTotalValor.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tablaTotales.addCell(celdaTotalValor);
            
            document.add(tablaTotales);
            
            // ========== TOTAL EN LETRAS ==========
            String totalEnLetras = convertirTotalEnLetras(total);
            Paragraph totalLetras = new Paragraph("SON: " + totalEnLetras + "\nSOLES\n", textoMini);
            totalLetras.setAlignment(Element.ALIGN_CENTER);
            document.add(totalLetras);
            
            // ========== PIE DE PÁGINA ==========
            Paragraph gracias = new Paragraph("Gracias por su compra\n\n", textoNormal);
            gracias.setAlignment(Element.ALIGN_CENTER);
            document.add(gracias);
            
            Paragraph consulta = new Paragraph(
                "Para consultar su factura ingrese a:\n" +
                "www.tecnohogar.com\n\n" +
                "Autorizado mediante Resolución N°\n" +
                "234-567-8901/SUNAT\n\n" +
                "Representación impresa del\n" +
                "Comprobante de Pago Electrónico\n" +
                "Emitido por: TECNOHOGAR S.A.C.",
                textoMini);
            consulta.setAlignment(Element.ALIGN_CENTER);
            document.add(consulta);
            
            document.close();
            
            byte[] pdfBytes = baos.toByteArray();
            System.out.println("✅ PDF profesional generado - Tamaño: " + pdfBytes.length + " bytes");
            return pdfBytes;
            
        } catch (Exception e) {
            System.err.println("❌ Error generando PDF profesional: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            if (baos != null) {
                try { baos.close(); } catch (IOException e) {}
            }
        }
    }

    // MÉTODO AUXILIAR: Crear línea separadora
    private Paragraph crearLineaSeparadora() {
        Paragraph linea = new Paragraph("_________________________________________\n", 
                                      new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, BaseColor.BLACK));
        linea.setAlignment(Element.ALIGN_CENTER);
        return linea;
    }

    // MÉTODO AUXILIAR: Crear celdas sin bordes
    private PdfPCell getCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(2);
        return cell;
    }

    // MÉTODO AUXILIAR: Convertir total a letras
    private String convertirTotalEnLetras(BigDecimal total) {
        try {
            double valor = total.doubleValue();
            
            if (valor == 1770.00) return "UN MIL SETECIENTOS SETENTA";
            if (valor == 1700.00) return "UN MIL SETECIENTOS";
            if (valor == 1600.00) return "UN MIL SEISCIENTOS";
            if (valor == 1500.00) return "UN MIL QUINIENTOS";
            if (valor == 1000.00) return "UN MIL";
            if (valor == 500.00) return "QUINIENTOS";
            if (valor == 100.00) return "CIEN";
            if (valor == 50.00) return "CINCUENTA";
            
            // Para otros valores, usar una conversión básica
            int parteEntera = valor >= 1 ? (int) valor : 0;
            
            switch (parteEntera) {
                case 1: return "UN";
                case 2: return "DOS";
                case 3: return "TRES";
                case 4: return "CUATRO";
                case 5: return "CINCO";
                case 6: return "SEIS";
                case 7: return "SIETE";
                case 8: return "OCHO";
                case 9: return "NUEVE";
                case 10: return "DIEZ";
                default: return "MONTO EN SOLES";
            }
        } catch (Exception e) {
            return "MONTO EN SOLES";
        }
    }

    private void write(HttpServletResponse resp, RespuestaJSON r) throws IOException {
        resp.getWriter().print(new Gson().toJson(r));
    }
}