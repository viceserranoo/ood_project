package com.duoc.ecoprint.model;

public abstract class OrdenImpresion implements Resumible {
    private String id;
    private String codigo;
    private String descripcion;
    private int cantidad_copias;
    private String estado;
    private String tipoEstado;
    private double valorTotal;
    private Cliente cliente;

    public OrdenImpresion(String id, String codigo, String descripcion, int cantidad_copias, String estado, String tipoEstado, double valorTotal, Cliente cliente) {
        this.id = id;
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidad_copias = cantidad_copias;
        this.estado = estado;
        this.tipoEstado = tipoEstado;
        this.valorTotal = valorTotal;
        this.cliente = cliente;
    }

    public OrdenImpresion() {
        this("","","",0,"","",0,new Cliente());
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.equals("IMP-")){
            throw new IllegalArgumentException("El ocdigo debe tener el formato IMP-0000.");
        }
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null){
            throw new IllegalArgumentException("La descripción no puede estar vacia.");
        }
    }

    public int getCantidad_copias() {
        return cantidad_copias;
    }

    public void setCantidad_copias(int cantidad_copias) {
        if (cantidad_copias < 1 || cantidad_copias > 100){
            throw new IllegalArgumentException("La cantidad de copias solo pueden ser de 1 y 100.");
        }
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getTipoEstado() {
        return tipoEstado;
    }

    public void setTipoEstado(String tipoEstado) {
        this.tipoEstado = tipoEstado;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public abstract int calcularValor();

    public abstract String obtenerResumen();


}
