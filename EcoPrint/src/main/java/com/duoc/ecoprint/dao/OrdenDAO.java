package com.duoc.ecoprint.dao;

import com.duoc.ecoprint.model.OrdenImpresion;

import java.util.List;

public interface OrdenDAO {
    public boolean guardar(OrdenImpresion o);
    public OrdenDAO buscarPorCodigo(String cod);
    public List<OrdenImpresion> listarTodas();
    public boolean actualizarEstado();
    public boolean eliminar(String codigo);
}
