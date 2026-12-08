package com.duoc.ecoprint.dao;

import com.duoc.ecoprint.dao.PersistenciaException;
import com.duoc.ecoprint.model.Cliente;

import java.util.List;

public interface ClienteDAO {
    void guardar(Cliente cliente) throws PersistenciaException;
    List<Cliente> listarTodos() throws PersistenciaException;
    Cliente buscarPorCodigo(String codigo) throws PersistenciaException;
}
