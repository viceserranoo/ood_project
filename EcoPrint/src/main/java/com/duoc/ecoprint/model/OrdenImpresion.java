package com.duoc.ecoprint.model;

public abstract class OrdenImpresion implements Resumible {
    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_EN_PROCESO = "En proceso";
    public static final String ESTADO_FINALIZADA = "Finalizada";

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
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null){
            throw new IllegalArgumentException("La descripción no puede estar vacia.");
        }
        this.descripcion = descripcion;
    }

    public int getCantidad_copias() {
        return cantidad_copias;
    }

    public void setCantidad_copias(int cantidad_copias) {
        if (cantidad_copias < 1 || cantidad_copias > 100){
            throw new IllegalArgumentException("La cantidad de copias solo pueden ser de 1 y 100.");
        }
        this.cantidad_copias = cantidad_copias;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!ESTADO_PENDIENTE.equals(estado) && !ESTADO_EN_PROCESO.equals(estado) && !ESTADO_FINALIZADA.equals(estado))
        {
            throw new IllegalArgumentException("Estado no válido: " + estado);
        }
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
        if (cliente == null){
            throw new IllegalArgumentException("Toda orden debe tener un cliente al menos.");
        }
        this.cliente = cliente;
    }

    public abstract int calcularValor();

    public abstract String obtenerResumen();

    public abstract String getTipo();

    public void avanzarEstado() {
        if (ESTADO_PENDIENTE.equals(this.estado)) {
            this.estado = ESTADO_EN_PROCESO;
        } else if (ESTADO_EN_PROCESO.equals(this.estado)) {
            this.estado = ESTADO_FINALIZADA;
        } else {
            throw new IllegalStateException("La orden ya está Finalizada y no puede avanzar más.");
        }
    }

    public boolean editableOeliminable(){
        return ESTADO_FINALIZADA.equals(this.estado);
    }

}
