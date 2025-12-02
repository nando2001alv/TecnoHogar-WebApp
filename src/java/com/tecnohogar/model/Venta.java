package com.tecnohogar.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Venta {
    private int id;
    private int clienteId;
    private Timestamp fecha;
    private BigDecimal subtotal;
    private BigDecimal igv;
    private BigDecimal total;
    
    public Venta() {}
    
    public Venta(int clienteId, BigDecimal subtotal, BigDecimal igv, BigDecimal total) {
        this.clienteId = clienteId;
        this.subtotal = subtotal;
        this.igv = igv;
        this.total = total;
    }
    
    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }
    
    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }
    
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    
    public BigDecimal getIgv() { return igv; }
    public void setIgv(BigDecimal igv) { this.igv = igv; }
    
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
}