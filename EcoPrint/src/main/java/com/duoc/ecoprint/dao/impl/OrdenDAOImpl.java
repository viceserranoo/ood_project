package com.duoc.ecoprint.dao.impl;

import com.duoc.ecoprint.dao.OrdenDAO;
import com.duoc.ecoprint.model.OrdenImpresion;

import java.util.List;

public class OrdenDAOImpl implements OrdenDAO {

    @Override
    public boolean guardar(OrdenImpresion o) {
        return false;
    }

    @Override
    public OrdenDAO buscarPorCodigo(String cod) {
        return null;
    }

    @Override
    public List<OrdenImpresion> listarTodas() {
        return List.of();
    }

    @Override
    public boolean actualizarEstado() {
        return false;
    }

    @Override
    public boolean eliminar(String codigo) {
        return false;
    }
}
