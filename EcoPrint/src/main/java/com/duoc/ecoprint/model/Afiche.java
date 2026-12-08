package com.duoc.ecoprint.model;

public class Afiche extends OrdenImpresion {
    public static final String TAM_A3 = "A3";
    public static final String TAM_A2 = "A2";
    public static final String ACAB_MATE = "Mate";
    public static final String ACAB_BRILLANTE = "Brillante";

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
        if (!TAM_A3.equalsIgnoreCase(tamano) && !TAM_A2.equalsIgnoreCase(tamano)) {
            throw new IllegalArgumentException("Tamaño inválido. Use 'A3' o 'A2'.");
        }
        this.tamano = tamano;
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) {
        if (!ACAB_MATE.equalsIgnoreCase(acabado) && !ACAB_BRILLANTE.equalsIgnoreCase(acabado)) {
            throw new IllegalArgumentException("El acabado es inválido, use 'Mate' o 'Brillante'.");
        }
        this.acabado = ACAB_BRILLANTE.equalsIgnoreCase(acabado) ? ACAB_BRILLANTE : ACAB_MATE;
    }

    @Override
    public int calcularValor() {
        int tarifaTamano = TAM_A2.equalsIgnoreCase(tamano) ? 3500 : 2000;
        int recargoAcabado = ACAB_BRILLANTE.equalsIgnoreCase(acabado) ? 500 : 0;
        return getCantidad_copias() * (tarifaTamano + recargoAcabado);
    }

    @Override
    public String obtenerResumen() {
        return "Afiche " + getCodigo() + ":\n" + "Copias: " + getCantidad_copias() +
                "\nTamaño: " + tamano +
                "\nAcabado: " + acabado +
                "\nTotal: " + calcularValor();
    }

    @Override
    public String getTipo(){
        return "Afiche";
    }
}
