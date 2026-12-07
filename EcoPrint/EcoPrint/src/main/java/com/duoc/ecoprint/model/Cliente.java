package com.duoc.ecoprint.model;

public class Cliente {
    private String id;
    private String codigo;
    private String nombre;
    private String rut;
    private String correo;

    public Cliente(String id, String codigo, String nombre, String rut, String correo) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.rut = rut;
        this.correo = correo;
    }

    public Cliente() {
        this("","","","","");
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
        if (codigo == null || !codigo.equals("CLI-")) {
            throw new IllegalArgumentException("El ocdigo debe tener el formato CLI-0000.");
        }
    }
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null){
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        }
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.equals(correo + "@gmail.com")){
            throw new IllegalArgumentException("El formato del correo no es valido.");
        }
    }

    @Override
    public String toString() {
        return "Cliente{" +
                "id='" + id + '\'' +
                ", codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", rut='" + rut + '\'' +
                ", correo='" + correo + '\'' +
                '}';
    }
}
