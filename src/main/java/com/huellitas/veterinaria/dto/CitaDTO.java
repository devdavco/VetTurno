package com.huellitas.veterinaria.dto;

import com.huellitas.veterinaria.model.Mascota;
import com.huellitas.veterinaria.model.Propietario;
import com.huellitas.veterinaria.model.Veterinario;

import java.time.LocalDateTime;

public class CitaDTO {
    private Long id;
    private LocalDateTime fechaHora;
    private String motivo;
    private String mascota;
    private String propietario;
    private String veterinario;

    public CitaDTO(Long id, LocalDateTime fechaHora, String motivo, Mascota mascota, Propietario propietario, Veterinario veterinario) {
        this.id = id;
        this.fechaHora = fechaHora;
        this.motivo = motivo;
        this.mascota = mascota.getNombre();
        this.propietario = propietario.getNombre();
        this.veterinario = veterinario.getNombre();
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getMascota() {
        return mascota;
    }

    public String getPropietario() {
        return propietario;
    }

    public String getVeterinario() {
        return veterinario;
    }
}
