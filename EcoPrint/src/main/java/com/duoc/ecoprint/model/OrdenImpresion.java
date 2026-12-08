package com.duoc.ecoprint.model;

import java.util.Objects;

public abstract class OrdenImpresion implements Resumible {

    private String codigo;
    private String descripcion;
    private int cantidadCopias;
    private String estado;
    private Cliente cliente;

    public OrdenImpresion() {
        this("", "", 1, "Pendiente", null);
    }

    public OrdenImpresion(String codigo, String descripcion, int cantidadCopias, String estado, Cliente cliente) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadCopias(cantidadCopias);
        this.estado = (estado != null && !estado.trim().isEmpty()) ? estado.trim() : "Pendiente";
        this.cliente = cliente;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo != null && codigo.matches("^IMP-\\d{4}$")) {
            this.codigo = codigo.trim();
        } else if (codigo != null && !codigo.trim().isEmpty()) {
            this.codigo = codigo.trim();
        } else {
            this.codigo = "";
        }
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion != null && !descripcion.trim().isEmpty()) {
            this.descripcion = descripcion.trim();
        } else {
            this.descripcion = "";
        }
    }

    public int getCantidadCopias() {
        return cantidadCopias;
    }

    public void setCantidadCopias(int cantidadCopias) {
        if (cantidadCopias >= 1 && cantidadCopias <= 100) {
            this.cantidadCopias = cantidadCopias;
        } else {
            this.cantidadCopias = 1;
        }
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado != null && !estado.trim().isEmpty()) {
            this.estado = estado.trim();
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    @Override
    public abstract String obtenerResumen();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrdenImpresion orden = (OrdenImpresion) o;
        return Objects.equals(codigo, orden.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
