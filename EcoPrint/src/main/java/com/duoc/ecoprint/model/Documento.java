package com.duoc.ecoprint.model;

public class Documento extends OrdenImpresion {

    private int numeroPaginas;
    private boolean color;

    public Documento() {
        super();
        this.numeroPaginas = 1;
        this.color = false;
    }

    public Documento(String codigo, String descripcion, int cantidadCopias, String estado, Cliente cliente, int numeroPaginas, boolean color) {
        super(codigo, descripcion, cantidadCopias, estado, cliente);
        setNumeroPaginas(numeroPaginas);
        this.color = color;
    }

    public int getNumeroPaginas() {
        return numeroPaginas;
    }

    public void setNumeroPaginas(int numeroPaginas) {
        if (numeroPaginas >= 1 && numeroPaginas <= 500) {
            this.numeroPaginas = numeroPaginas;
        } else {
            this.numeroPaginas = 1;
        }
    }

    public boolean isColor() {
        return color;
    }

    public void setColor(boolean color) {
        this.color = color;
    }

    @Override
    public int calcularValor() {
        int tarifaPorPagina = this.color ? 150 : 50;
        return getCantidadCopias() * this.numeroPaginas * tarifaPorPagina;
    }

    @Override
    public String obtenerResumen() {
        String modalidad = this.color ? "Color ($150/pág)" : "Blanco y Negro ($50/pág)";
        return String.format("Documento [Código: %s | Cliente: %s | Copias: %d | Páginas: %d | Modalidad: %s | Total: $%d]",
                getCodigo(),
                (getCliente() != null ? getCliente().getNombre() : "Sin Cliente"),
                getCantidadCopias(),
                this.numeroPaginas,
                modalidad,
                calcularValor());
    }
}