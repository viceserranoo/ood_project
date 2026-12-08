package com.duoc.ecoprint.dao;

import com.duoc.ecoprint.model.Cliente;

import java.util.List;

public interface ClienteDAO {
    public boolean guardar(Cliente c);
    public Cliente buscarPorCodigo(String cod);
    public List<Cliente> listarTodos();
}
