package com.tecnohogar.dao;

import com.tecnohogar.model.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {
    boolean registrar(Cliente c) throws SQLException;
    Cliente validarLogin(String email, String password) throws SQLException;
    boolean existeEmail(String email) throws SQLException;

    List<Cliente> listar() throws SQLException;   // ← NUEVO
}
