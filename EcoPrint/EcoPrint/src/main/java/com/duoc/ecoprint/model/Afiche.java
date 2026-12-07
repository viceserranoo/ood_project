package com.duoc.ecoprint.model;

public class Afiche extends OrdenImpresion {
    private String tamano;
    private String acabado;

    public Afiche(String id, String codigo, String descripcion, int cantidad_copias, String estado, String tipoEstado, double valorTotal, Cliente cliente, String tamano, String acabado) {
        super(id, codigo, descripcion, cantidad_copias, estado, tipoEstado, valorTotal, cliente);
        this.tamano = tamano;
        this.acabado = acabado;
    }

    public Afiche() {
        this("","","",0,"","",0,new Cliente(),"","");
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) {
        this.acabado = acabado;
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
