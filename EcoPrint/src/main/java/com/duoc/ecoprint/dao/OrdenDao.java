package com.duoc.ecoprint.dao;

import com.duoc.ecoprint.dao.PersistenciaException;
import com.duoc.ecoprint.model.OrdenImpresion;

import java.util.List;

public interface OrdenDAO {
    void guardar(OrdenImpresion orden) throws PersistenciaException;
    void actualizar(OrdenImpresion orden) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
    List<OrdenImpresion> listarTodas() throws PersistenciaException;
}
