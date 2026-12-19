package com.huellitas.veterinaria.service;

import com.huellitas.veterinaria.model.Propietario;
import com.huellitas.veterinaria.model.Rol;
import com.huellitas.veterinaria.model.Veterinario;
import com.huellitas.veterinaria.repository.VeterinarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VeterinarioService {
    private final VeterinarioRepository veterinarioRepository;

    @Autowired
    public VeterinarioService(VeterinarioRepository veterinarioRepository) {
        this.veterinarioRepository = veterinarioRepository;
    }

    public List<Veterinario> listarVeterinarios() {
        return veterinarioRepository.findAll();
    }

    public Veterinario agregarVeterinario(Veterinario veterinario) {
        return veterinarioRepository.save(veterinario);
    }
}
