package com.huellitas.veterinaria.dto;

public class PropietarioDTO {
    private Long id;
    private String nombre;
    private String telefono;
    private String email;

    public PropietarioDTO(Long id, String nombre, String telefono, String email) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getEmail() {
        return email;
    }
}
