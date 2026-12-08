package com.duoc.ecoprint.dao.impl;

import com.duoc.ecoprint.dao.ConexionBD;
import com.duoc.ecoprint.dao.OrdenDAO;
import com.duoc.ecoprint.dao.PersistenciaException;
import com.duoc.ecoprint.model.Afiche;
import com.duoc.ecoprint.model.Cliente;
import com.duoc.ecoprint.model.Documento;
import com.duoc.ecoprint.model.OrdenImpresion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenDAOImpl implements OrdenDAO {

    private int obtenerIdClientePorCodigo(Connection conn, String codigoCliente) throws SQLException, PersistenciaException {
        String sql = "SELECT ID FROM CLIENTE WHERE CODIGO = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigoCliente);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("ID");
                }
                throw new PersistenciaException("No existe un cliente con código: " + codigoCliente);
            }
        }
    }

    @Override
    public void guardar(OrdenImpresion orden) throws PersistenciaException {
        String sqlOrden = "INSERT INTO ORDEN_IMPRESION " +
                "(CODIGO, CLIENTE_ID, DESCRIPCION, CANTIDAD_COPIAS, ESTADO, TIPO_ORDEN, VALOR_TOTAL) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.abrir();
            conn.setAutoCommit(false);

            int clienteId = obtenerIdClientePorCodigo(conn, orden.getCliente().getCodigo());
            String tipoOrden = (orden instanceof Documento) ? "Documento" : "Afiche";

            int ordenIdGenerado;
            try (PreparedStatement stmtOrden = conn.prepareStatement(sqlOrden, Statement.RETURN_GENERATED_KEYS)) {
                stmtOrden.setString(1, orden.getCodigo());
                stmtOrden.setInt(2, clienteId);
                stmtOrden.setString(3, orden.getDescripcion());
                stmtOrden.setInt(4, orden.getCantidadCopias());
                stmtOrden.setString(5, orden.getEstado());
                stmtOrden.setString(6, tipoOrden);
                stmtOrden.setDouble(7, orden.calcularValor());

                int filas = stmtOrden.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se pudo insertar la orden base.");
                }

                try (ResultSet keys = stmtOrden.getGeneratedKeys()) {
                    if (keys.next()) {
                        ordenIdGenerado = keys.getInt(1);
                    } else {
                        throw new PersistenciaException("No se obtuvo el ID generado de la orden.");
                    }
                }
            }

            if (orden instanceof Documento doc) {
                String sqlDoc = "INSERT INTO DOCUMENTO (ORDEN_ID, NUM_PAGINAS, MODALIDAD) VALUES (?, ?, ?)";
                try (PreparedStatement stmtDoc = conn.prepareStatement(sqlDoc)) {
                    stmtDoc.setInt(1, ordenIdGenerado);
                    stmtDoc.setInt(2, doc.getNumeroPaginas());
                    stmtDoc.setString(3, doc.isColor() ? "Color" : "Blanco y negro");
                    if (stmtDoc.executeUpdate() == 0) {
                        throw new PersistenciaException("No se pudo insertar el detalle del documento.");
                    }
                }
            } else if (orden instanceof Afiche afiche) {
                String sqlAfiche = "INSERT INTO AFICHE (ORDEN_ID, TAMANO, ACABADO) VALUES (?, ?, ?)";
                try (PreparedStatement stmtAfiche = conn.prepareStatement(sqlAfiche)) {
                    stmtAfiche.setInt(1, ordenIdGenerado);
                    stmtAfiche.setString(2, afiche.getTamano());
                    stmtAfiche.setString(3, afiche.isBrillante() ? "Brillante" : "Mate");
                    if (stmtAfiche.executeUpdate() == 0) {
                        throw new PersistenciaException("No se pudo insertar el detalle del afiche.");
                    }
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new PersistenciaException("Error al guardar la orden: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    ConexionBD.cerrar(conn);
                } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public void actualizar(OrdenImpresion orden) throws PersistenciaException {
        String sqlBuscarId = "SELECT ID, TIPO_ORDEN FROM ORDEN_IMPRESION WHERE CODIGO = ?";
        String sqlUpdateOrden = "UPDATE ORDEN_IMPRESION SET " +
                "CLIENTE_ID = ?, DESCRIPCION = ?, CANTIDAD_COPIAS = ?, ESTADO = ?, TIPO_ORDEN = ?, VALOR_TOTAL = ? " +
                "WHERE ID = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.abrir();
            conn.setAutoCommit(false);

            int ordenId;
            String tipoAnterior;
            try (PreparedStatement stmtBuscar = conn.prepareStatement(sqlBuscarId)) {
                stmtBuscar.setString(1, orden.getCodigo());
                try (ResultSet rs = stmtBuscar.executeQuery()) {
                    if (!rs.next()) {
                        throw new PersistenciaException("No existe la orden con código: " + orden.getCodigo());
                    }
                    ordenId = rs.getInt("ID");
                    tipoAnterior = rs.getString("TIPO_ORDEN");
                }
            }

            int clienteId = obtenerIdClientePorCodigo(conn, orden.getCliente().getCodigo());
            String tipoNuevo = (orden instanceof Documento) ? "Documento" : "Afiche";

            try (PreparedStatement stmtOrden = conn.prepareStatement(sqlUpdateOrden)) {
                stmtOrden.setInt(1, clienteId);
                stmtOrden.setString(2, orden.getDescripcion());
                stmtOrden.setInt(3, orden.getCantidadCopias());
                stmtOrden.setString(4, orden.getEstado());
                stmtOrden.setString(5, tipoNuevo);
                stmtOrden.setDouble(6, orden.calcularValor());
                stmtOrden.setInt(7, ordenId);

                if (stmtOrden.executeUpdate() == 0) {
                    throw new PersistenciaException("No se actualizó ninguna fila en ORDEN_IMPRESION.");
                }
            }

            if (!tipoAnterior.equalsIgnoreCase(tipoNuevo)) {
                String tablaBorrar = "Documento".equalsIgnoreCase(tipoAnterior) ? "DOCUMENTO" : "AFICHE";
                try (PreparedStatement stmtDel = conn.prepareStatement("DELETE FROM " + tablaBorrar + " WHERE ORDEN_ID = ?")) {
                    stmtDel.setInt(1, ordenId);
                    stmtDel.executeUpdate();
                }

                if (orden instanceof Documento doc) {
                    try (PreparedStatement stmtDoc = conn.prepareStatement(
                            "INSERT INTO DOCUMENTO (ORDEN_ID, NUM_PAGINAS, MODALIDAD) VALUES (?, ?, ?)")) {
                        stmtDoc.setInt(1, ordenId);
                        stmtDoc.setInt(2, doc.getNumeroPaginas());
                        stmtDoc.setString(3, doc.isColor() ? "Color" : "Blanco y negro");
                        stmtDoc.executeUpdate();
                    }
                } else if (orden instanceof Afiche afiche) {
                    try (PreparedStatement stmtAfiche = conn.prepareStatement(
                            "INSERT INTO AFICHE (ORDEN_ID, TAMANO, ACABADO) VALUES (?, ?, ?)")) {
                        stmtAfiche.setInt(1, ordenId);
                        stmtAfiche.setString(2, afiche.getTamano());
                        stmtAfiche.setString(3, afiche.isBrillante() ? "Brillante" : "Mate");
                        stmtAfiche.executeUpdate();
                    }
                }
            } else {
                if (orden instanceof Documento doc) {
                    try (PreparedStatement stmtDoc = conn.prepareStatement(
                            "UPDATE DOCUMENTO SET NUM_PAGINAS = ?, MODALIDAD = ? WHERE ORDEN_ID = ?")) {
                        stmtDoc.setInt(1, doc.getNumeroPaginas());
                        stmtDoc.setString(2, doc.isColor() ? "Color" : "Blanco y negro");
                        stmtDoc.setInt(3, ordenId);
                        stmtDoc.executeUpdate();
                    }
                } else if (orden instanceof Afiche afiche) {
                    try (PreparedStatement stmtAfiche = conn.prepareStatement(
                            "UPDATE AFICHE SET TAMANO = ?, ACABADO = ? WHERE ORDEN_ID = ?")) {
                        stmtAfiche.setString(1, afiche.getTamano());
                        stmtAfiche.setString(2, afiche.isBrillante() ? "Brillante" : "Mate");
                        stmtAfiche.setInt(3, ordenId);
                        stmtAfiche.executeUpdate();
                    }
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new PersistenciaException("Error al actualizar la orden: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    ConexionBD.cerrar(conn);
                } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM ORDEN_IMPRESION WHERE CODIGO = ?";
        try (Connection conn = ConexionBD.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigo);
            int filas = stmt.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró ninguna orden con código " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la orden: " + e.getMessage(), e);
        }
    }

    @Override
    public List<OrdenImpresion> listarTodas() throws PersistenciaException {
        List<OrdenImpresion> lista = new ArrayList<>();
        String sql = "SELECT o.CODIGO, o.DESCRIPCION, o.CANTIDAD_COPIAS, o.ESTADO, o.TIPO_ORDEN, " +
                "d.NUM_PAGINAS, d.MODALIDAD, " +
                "a.TAMANO, a.ACABADO, " +
                "c.CODIGO AS CLI_CODIGO, c.NOMBRE AS CLI_NOMBRE, c.EMAIL AS CLI_CORREO " +
                "FROM ORDEN_IMPRESION o " +
                "INNER JOIN CLIENTE c ON o.CLIENTE_ID = c.ID " +
                "LEFT JOIN DOCUMENTO d ON o.ID = d.ORDEN_ID " +
                "LEFT JOIN AFICHE a ON o.ID = a.ORDEN_ID " +
                "ORDER BY o.CODIGO ASC";

        try (Connection conn = ConexionBD.abrir();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Cliente cli = new Cliente(
                        rs.getString("CLI_CODIGO"),
                        rs.getString("CLI_NOMBRE"),
                        rs.getString("CLI_CORREO")
                );

                String tipo = rs.getString("TIPO_ORDEN");
                if ("Documento".equalsIgnoreCase(tipo)) {
                    Documento doc = new Documento();
                    doc.setCodigo(rs.getString("CODIGO"));
                    doc.setDescripcion(rs.getString("DESCRIPCION"));
                    doc.setCantidadCopias(rs.getInt("CANTIDAD_COPIAS"));
                    doc.setEstado(rs.getString("ESTADO"));
                    doc.setCliente(cli);
                    doc.setNumeroPaginas(rs.getInt("NUM_PAGINAS"));
                    doc.setColor("Color".equalsIgnoreCase(rs.getString("MODALIDAD")));
                    lista.add(doc);
                } else if ("Afiche".equalsIgnoreCase(tipo)) {
                    Afiche afiche = new Afiche();
                    afiche.setCodigo(rs.getString("CODIGO"));
                    afiche.setDescripcion(rs.getString("DESCRIPCION"));
                    afiche.setCantidadCopias(rs.getInt("CANTIDAD_COPIAS"));
                    afiche.setEstado(rs.getString("ESTADO"));
                    afiche.setCliente(cli);
                    afiche.setTamano(rs.getString("TAMANO"));
                    afiche.setBrillante("Brillante".equalsIgnoreCase(rs.getString("ACABADO")));
                    lista.add(afiche);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar órdenes: " + e.getMessage(), e);
        }
        return lista;
    }
}