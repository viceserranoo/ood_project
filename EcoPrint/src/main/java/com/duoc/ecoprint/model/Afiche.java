package com.duoc.ecoprint.model;

public class Afiche extends OrdenImpresion {

    private String tamano;
    private boolean brillante;

    public Afiche() {
        super();
        this.tamano = "A3";
        this.brillante = false;
    }

    public Afiche(String codigo, String descripcion, int cantidadCopias, String estado, Cliente cliente, String tamano, boolean brillante) {
        super(codigo, descripcion, cantidadCopias, estado, cliente);
        setTamano(tamano);
        this.brillante = brillante;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (tamano != null && (tamano.equalsIgnoreCase("A2") || tamano.equalsIgnoreCase("A3"))) {
            this.tamano = tamano.toUpperCase();
        } else {
            this.tamano = "A3";
        }
    }

    public boolean isBrillante() {
        return brillante;
    }

    public void setBrillante(boolean brillante) {
        this.brillante = brillante;
    }

    @Override
    public int calcularValor() {
        int tarifaTamano = "A2".equalsIgnoreCase(this.tamano) ? 3500 : 2000;
        int recargoAcabado = this.brillante ? 500 : 0;
        return getCantidadCopias() * (tarifaTamano + recargoAcabado);
    }

    @Override
    public String obtenerResumen() {
        String acabadoStr = this.brillante ? "Brillante (+$500)" : "Mate ($0)";
        return String.format("Afiche [Código: %s | Cliente: %s | Copias: %d | Tamaño: %s | Acabado: %s | Total: $%d]",
                getCodigo(),
                (getCliente() != null ? getCliente().getNombre() : "Sin Cliente"),
                getCantidadCopias(),
                this.tamano,
                acabadoStr,
                calcularValor());
    }
}