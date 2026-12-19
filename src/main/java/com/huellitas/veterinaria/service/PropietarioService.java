package com.huellitas.veterinaria.service;

import com.huellitas.veterinaria.model.Propietario;
import com.huellitas.veterinaria.repository.PropietarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PropietarioService {
    private final PropietarioRepository propietarioRepository;

    @Autowired
    public PropietarioService(PropietarioRepository propietarioRepository) {
        this.propietarioRepository = propietarioRepository;
    }

    public List<Propietario> listarPropietarios() {
        return propietarioRepository.findAll();
    }

    public Propietario agregarPropietario(Propietario propietario) {
        return propietarioRepository.save(propietario);
    }
}
