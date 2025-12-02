package com.tecnohogar.dao.impl;

import com.tecnohogar.dao.AdministradorDAO;
import com.tecnohogar.model.Administrador;
import com.tecnohogar.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdministradorDAOImpl implements AdministradorDAO {

    @Override
    public boolean registrar(Administrador admin) throws SQLException {
        String sql = "INSERT INTO administrador (nombres, apellidos, email, password) VALUES (?,?,?,?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, admin.getNombres());
            ps.setString(2, admin.getApellidos());
            ps.setString(3, admin.getEmail());
            ps.setString(4, admin.getPassword());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Administrador validarLogin(String email, String password) throws SQLException {
        String sql = "SELECT id, nombres, apellidos, email FROM administrador WHERE email=? AND password=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Administrador a = new Administrador();
                    a.setId(rs.getInt("id"));
                    a.setNombres(rs.getString("nombres"));
                    a.setApellidos(rs.getString("apellidos"));
                    a.setEmail(rs.getString("email"));
                    return a;
                } else {
                    return null;
                }
            }
        }
    }

    @Override
    public boolean existeEmail(String email) throws SQLException {
        String sql = "SELECT id FROM administrador WHERE email = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
