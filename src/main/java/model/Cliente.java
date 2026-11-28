package model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Cliente {
    private String cliente_id;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String fecha_registro;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password_hash;

    private String rol = "CLIENTE";

    public Cliente() {}

    public Cliente(String cliente_id, String nombre, String apellido, String email, String telefono, String fecha_registro) {
        this.cliente_id = cliente_id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.telefono = telefono;
        this.fecha_registro = fecha_registro;
        this.rol = "CLIENTE";
    }

    public Cliente(String cliente_id, String nombre, String apellido, String email, String telefono, String fecha_registro, String password_hash, String rol) {
        this(cliente_id, nombre, apellido, email, telefono, fecha_registro);
        this.password_hash = password_hash;
        this.rol = (rol != null && !rol.trim().isEmpty()) ? rol.trim() : "CLIENTE";
    }

    public String getCliente_id() {
        return cliente_id;
    }

    public void setCliente_id(String cliente_id) {
        this.cliente_id = cliente_id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getFecha_registro() {
        return fecha_registro;
    }

    public void setFecha_registro(String fecha_registro) {
        this.fecha_registro = fecha_registro;
    }

    public String getPassword_hash() {
        return password_hash;
    }

    public void setPassword_hash(String password_hash) {
        this.password_hash = password_hash;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
