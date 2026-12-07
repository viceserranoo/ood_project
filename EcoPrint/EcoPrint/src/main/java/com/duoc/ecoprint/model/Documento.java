package com.duoc.ecoprint.model;

public class Documento extends OrdenImpresion {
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
        this.numPaginas = numPaginas;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        this.modalidad = modalidad;
    }

    @Override
    public int calcularValor() {
        return 0;
    }

    @Override
    public String obtenerResumen() {
        return "";
    }
}
