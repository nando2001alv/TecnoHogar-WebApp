package com.tecnohogar.util;

import java.util.HashMap;
import java.util.Map;

public class RespuestaJSON {
    private String estado;
    private String mensaje;
    private Map<String, Object> data = new HashMap<>();

    public RespuestaJSON() {}

    public static RespuestaJSON ok(String mensaje) {
        RespuestaJSON r = new RespuestaJSON();
        r.setEstado("ok");
        r.setMensaje(mensaje);
        return r;
    }

    public static RespuestaJSON error(String mensaje) {
        RespuestaJSON r = new RespuestaJSON();
        r.setEstado("error");
        r.setMensaje(mensaje);
        return r;
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public Map<String, Object> getData() { return data; }
    public void setData(Map<String, Object> data) { this.data = data; }

    public void addData(String key, Object value) { this.data.put(key, value); }
}
