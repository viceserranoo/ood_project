package com.duoc.ecoprint.dao;

import com.duoc.ecoprint.model.Cliente;
import java.util.List;

public interface ClienteDAO {
    void guardar(Cliente c);
    Cliente buscarPorCodigo(String cod);
    List<Cliente> listarTodos();
}