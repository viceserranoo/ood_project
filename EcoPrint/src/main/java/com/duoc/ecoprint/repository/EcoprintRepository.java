package com.duoc.ecoprint.repository;

import com.duoc.ecoprint.dao.OrdenDAO;
import com.duoc.ecoprint.model.Cliente;
import com.duoc.ecoprint.model.OrdenImpresion;
import java.sql.SQLException;
import java.util.List;

public class EcoprintRepository {
    private final OrdenDAO ordenDAO;

    public EcoprintRepository(OrdenDAO ordenDAO) {
        this.ordenDAO = ordenDAO;
    }

    public void registrarOrden(OrdenImpresion orden) throws SQLException {
        if (buscarOrden(orden.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una orden con el código " + orden.getCodigo());
        }
        ordenDAO.guardar(orden);
    }

    public void avanzarEstadoOrden(OrdenImpresion orden) throws SQLException {
        orden.avanzarEstado(); // Lanza excepción si ya está Finalizada
        ordenDAO.actualizarEstado();
    }

    public void eliminarOrden(OrdenImpresion orden) throws SQLException {
        if (!orden.editableOeliminable()) {
            throw new IllegalStateException("No se puede eliminar una orden Finalizada.");
        }
        ordenDAO.eliminar(orden.getCodigo());
    }

    public OrdenImpresion buscarOrden(String codigoOrden) throws SQLException {
        for (OrdenImpresion o : ordenDAO.listarTodas()) {
            if (o.getCodigo().equalsIgnoreCase(codigoOrden)) return o;
        }
        return null;
    }

    public List<OrdenImpresion> buscarOrden(Cliente cliente) throws SQLException {
        return ordenDAO.listarTodas().stream()
                .filter(o -> o.getCliente().getCodigo().equalsIgnoreCase(cliente.getCodigo()))
                .toList();
    }
}
