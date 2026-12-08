package com.duoc.ecoprint.dao.impl;

import com.duoc.ecoprint.dao.ClienteDAO;
import com.duoc.ecoprint.dao.ConexionBD;
import com.duoc.ecoprint.dao.PersistenciaException;
import com.duoc.ecoprint.model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public void guardar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO CLIENTE (CODIGO, NOMBRE, EMAIL) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cliente.getCodigo());
            stmt.setString(2, cliente.getNombre());
            stmt.setString(3, cliente.getCorreo());

            int filas = stmt.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo insertar el cliente en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT CODIGO, NOMBRE, EMAIL FROM CLIENTE ORDER BY NOMBRE ASC";
        try (Connection conn = ConexionBD.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("CODIGO"),
                        rs.getString("NOMBRE"),
                        rs.getString("EMAIL")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar clientes: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Cliente buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT CODIGO, NOMBRE, EMAIL FROM CLIENTE WHERE CODIGO = ?";
        try (Connection conn = ConexionBD.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("CODIGO"),
                            rs.getString("NOMBRE"),
                            rs.getString("EMAIL")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar cliente por código: " + e.getMessage(), e);
        }
        return null;
    }
}