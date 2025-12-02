package com.tecnohogar.dao;

import com.tecnohogar.model.Administrador;
import java.sql.SQLException;

public interface AdministradorDAO {
    boolean registrar(Administrador admin) throws SQLException;
    Administrador validarLogin(String email, String password) throws SQLException;
    boolean existeEmail(String email) throws SQLException;
}
