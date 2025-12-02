package com.tecnohogar.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/tecnohogar?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root"; // <-- cambia si tu usuario es distinto
    private static final String PASS = "";     // <-- coloca tu contraseña si aplica

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            ex.printStackTrace();
        }
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
