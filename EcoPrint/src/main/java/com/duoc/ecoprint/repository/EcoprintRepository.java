package com.duoc.ecoprint.repository;

import com.duoc.ecoprint.dao.ClienteDAO;
import com.duoc.ecoprint.dao.OrdenDAO;
import com.duoc.ecoprint.model.Cliente;
import com.duoc.ecoprint.model.OrdenImpresion;

import java.util.List;

public class EcoprintRepository {

    private final OrdenDAO ordenDAO;
    private final ClienteDAO clienteDAO;

    public EcoprintRepository(OrdenDAO ordenDAO, ClienteDAO clienteDAO) {
        this.ordenDAO = ordenDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<OrdenImpresion> listarOrdenes() {
        return ordenDAO.listarTodas();
    }

    public List<Cliente> listarClientes() {
        return clienteDAO.listarTodos();
    }

    public void registrarCliente(Cliente cliente) {
        if (clienteDAO.buscarPorCodigo(cliente.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el código " + cliente.getCodigo());
        }
        clienteDAO.guardar(cliente);
    }

    public void registrarOrden(OrdenImpresion orden) {
        if (buscarOrden(orden.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una orden registrada con el código " + orden.getCodigo());
        }
        ordenDAO.guardar(orden);
    }

    public void editarOrden(OrdenImpresion orden) {
        if (!orden.editableOEliminable()) {
            throw new IllegalStateException("Variante R1: Una orden en estado Finalizada no puede ser editada.");
        }
        ordenDAO.actualizar(orden);
    }

    public void avanzarEstadoOrden(OrdenImpresion orden) {
        orden.avanzarEstado();
        ordenDAO.actualizar(orden);
    }

    public void eliminarOrden(OrdenImpresion orden) {
        if (!orden.editableOEliminable()) {
            throw new IllegalStateException("Variante R1: Una orden en estado Finalizada no puede ser eliminada.");
        }
        ordenDAO.eliminar(orden.getCodigo());
    }

    public OrdenImpresion buscarOrden(String codigoOrden) {
        for (OrdenImpresion o : ordenDAO.listarTodas()) {
            if (o.getCodigo().equalsIgnoreCase(codigoOrden)) {
                return o;
            }
        }
        return null;
    }

    public List<OrdenImpresion> buscarOrden(Cliente cliente) {
        return ordenDAO.listarTodas().stream()
                .filter(o -> o.getCliente() != null && o.getCliente().getCodigo().equalsIgnoreCase(cliente.getCodigo()))
                .toList();
    }
}