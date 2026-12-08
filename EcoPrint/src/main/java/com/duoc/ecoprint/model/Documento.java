package com.duoc.ecoprint.model;

public abstract class Documento extends OrdenImpresion {
    public static final String MOD_BN = "Blanco y Negro";
    public static final String MOD_COLOR = "Color";

    private int numPaginas;
    private String modalidad;

    public Documento(String id, String codigo, String descripcion, int cantidad_copias, String estado, String tipoEstado, double valorTotal, Cliente cliente, int numPaginas, String modalidad) {
        super(id, codigo, descripcion, cantidad_copias, estado, tipoEstado, valorTotal, cliente);
        this.numPaginas = numPaginas;
        this.modalidad = modalidad;
    }

    public Documento() {
        this("","","",0,"","",0,new Cliente(),0,"");
    }

    public int getNumPaginas() {
        return numPaginas;
    }

    public void setNumPaginas(int numPaginas) {
        if (numPaginas < 1 || numPaginas > 500){
            throw new IllegalArgumentException("La cantidad de hojas solo pueden ser de 1 y 500.");
        }
        this.numPaginas = numPaginas;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        if (!MOD_BN.equalsIgnoreCase(modalidad) && !MOD_COLOR.equalsIgnoreCase(modalidad)) {
            throw new IllegalArgumentException("La modalidad es inválida, use 'Blanco y negro' o 'Color'.");
        }
        this.modalidad = MOD_COLOR.equalsIgnoreCase(modalidad) ? MOD_COLOR : MOD_BN;
    }

    @Override
    public int calcularValor() {
        int tarifa = MOD_COLOR.equalsIgnoreCase(modalidad) ? 150 : 50;
        return getCantidad_copias() * numPaginas * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Documento " + getCodigo() + ":\n" + "Copias: " + getCantidad_copias() +
               "\nNum Paginas: " + numPaginas +
                "\nModalidad: " + getModalidad() +
                "\nTotal: " + calcularValor();
    }

    @Override
    public String getTipo(){
        return "Documento";
    }
}
