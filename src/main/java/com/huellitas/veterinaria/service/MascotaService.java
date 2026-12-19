package com.huellitas.veterinaria.service;

import com.huellitas.veterinaria.model.Mascota;
import com.huellitas.veterinaria.model.Propietario;
import com.huellitas.veterinaria.repository.MascotaRepository;
import com.huellitas.veterinaria.repository.PropietarioRepository;
import com.huellitas.veterinaria.repository.VeterinarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MascotaService {
    private final VeterinarioRepository veterinarioRepository;
    private final PropietarioRepository propietarioRepository;
    private final MascotaRepository mascotaRepository;

    public MascotaService(VeterinarioRepository veterinarioRepository, PropietarioRepository propietarioRepository, MascotaRepository mascotaRepository) {
        this.veterinarioRepository = veterinarioRepository;
        this.propietarioRepository = propietarioRepository;
        this.mascotaRepository = mascotaRepository;
    }

    public List<Mascota> listarMascotas() {
        return mascotaRepository.findAll();
    }
    public List<Mascota> listarPorPropietario(Long propietarioId) {
        return mascotaRepository.findByPropietarioId(propietarioId);
    }
    public Mascota agregarMascota(Mascota mascota) {
        resolverPropietario(mascota);
        return mascotaRepository.save(mascota);
    }
    private void resolverPropietario(Mascota mascota) {
        if (mascota.getPropietario() != null
                && mascota.getPropietario().getId() != null) {
            Long id = mascota.getPropietario().getId();
            Propietario propietario = propietarioRepository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Propietario no encontrado: " + id));
            mascota.setPropietario(propietario);
        } else {
            throw new IllegalArgumentException("La mascota debe tener un propietario");
        }
    }

}
