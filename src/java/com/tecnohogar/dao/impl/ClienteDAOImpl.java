package com.tecnohogar.dao.impl;

import com.tecnohogar.dao.ClienteDAO;
import com.tecnohogar.model.Cliente;
import com.tecnohogar.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;


public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public boolean registrar(Cliente c) throws SQLException {
        String sql = "INSERT INTO cliente (nombres, apellidos, email, password) VALUES (?,?,?,?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombres());
            ps.setString(2, c.getApellidos());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getPassword());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Cliente validarLogin(String email, String password) throws SQLException {
        String sql = "SELECT id, nombres, apellidos, email FROM cliente WHERE email = ? AND password = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cliente c = new Cliente();
                    c.setId(rs.getInt("id"));
                    c.setNombres(rs.getString("nombres"));
                    c.setApellidos(rs.getString("apellidos"));
                    c.setEmail(rs.getString("email"));
                    return c;
                } else return null;
            }
        }
    }

    @Override
    public boolean existeEmail(String email) throws SQLException {
        String sql = "SELECT id FROM cliente WHERE email = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    @Override
public List<Cliente> listar() throws SQLException {
    String sql = "SELECT id, nombres, apellidos, email FROM cliente";
    List<Cliente> lista = new ArrayList<>();

    try (Connection con = ConexionBD.obtenerConexion();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            Cliente c = new Cliente();
            c.setId(rs.getInt("id"));
            c.setNombres(rs.getString("nombres"));
            c.setApellidos(rs.getString("apellidos"));
            c.setEmail(rs.getString("email"));
            lista.add(c);
        }
    }

    return lista;
}

}
