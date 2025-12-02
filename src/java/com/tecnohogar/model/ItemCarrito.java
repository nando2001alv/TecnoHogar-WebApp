package com.tecnohogar.model;

import java.math.BigDecimal;

public class ItemCarrito {
    private int productoId;
    private String codigo;
    private String nombre;
    private BigDecimal precioUnitario;
    private int cantidad;
    private String imagenRuta;

    public ItemCarrito() {}

    public ItemCarrito(int productoId, String codigo, String nombre, BigDecimal precioUnitario, int cantidad, String imagenRuta) {
        this.productoId = productoId;
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
        this.imagenRuta = imagenRuta;
    }

    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public java.math.BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(java.math.BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public String getImagenRuta() { return imagenRuta; }
    public void setImagenRuta(String imagenRuta) { this.imagenRuta = imagenRuta; }

    public java.math.BigDecimal getSubtotal() {
        return precioUnitario.multiply(new java.math.BigDecimal(cantidad));
    }
}
