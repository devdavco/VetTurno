package com.huellitas.veterinaria.service;

import com.huellitas.veterinaria.model.Propietario;
import com.huellitas.veterinaria.repository.PropietarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PropietarioService {
    private final PropietarioRepository propietarioRepository;

    public PropietarioService(PropietarioRepository propietarioRepository) {
        this.propietarioRepository = propietarioRepository;
    }

    public List<Propietario> listarPropietarios() {
        return propietarioRepository.findAll();
    }

    @Transactional
    public Propietario agregarPropietario(Propietario propietario) {
        // Verifica si el correo no es nulo y si ya está registrado en la base de datos
        if (propietario.getEmail() != null && !propietario.getEmail().isBlank()) {
            if (propietarioRepository.findByEmail(propietario.getEmail()).isPresent()) {
                throw new IllegalArgumentException("Ya existe un propietario registrado con el correo: " + propietario.getEmail());
            }
        }

        return propietarioRepository.save(propietario);
    }
}
