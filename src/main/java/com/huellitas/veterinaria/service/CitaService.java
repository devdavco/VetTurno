package com.huellitas.veterinaria.service;

import com.huellitas.veterinaria.dto.CitaDTO;
import com.huellitas.veterinaria.dto.CitaRequest;
import com.huellitas.veterinaria.model.Cita;
import com.huellitas.veterinaria.model.Mascota;
import com.huellitas.veterinaria.model.Veterinario;
import com.huellitas.veterinaria.repository.CitaRepository;
import com.huellitas.veterinaria.repository.MascotaRepository;
import com.huellitas.veterinaria.repository.VeterinarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final MascotaRepository mascotaRepository;
    private final VeterinarioRepository veterinarioRepository;

    public CitaService(CitaRepository citaRepository,
                       MascotaRepository mascotaRepository,
                       VeterinarioRepository veterinarioRepository) {
        this.citaRepository = citaRepository;
        this.mascotaRepository = mascotaRepository;
        this.veterinarioRepository = veterinarioRepository;
    }

    @Transactional
    public CitaDTO crearCita(CitaRequest request) {
        // 1. Comprobar que la fecha y hora sean futuras
        if (request.getFechaHora() == null || !request.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha y hora de la cita deben ser futuras.");
        }

        // 2. Buscar la mascota (rechaza si no existe)
        Mascota mascota = mascotaRepository.findById(request.getMascotaId())
                .orElseThrow(() -> new EntityNotFoundException("No existe la mascota con ID: " + request.getMascotaId()));

        // 3. Buscar el veterinario (rechaza si no existe)
        Veterinario veterinario = veterinarioRepository.findById(request.getVeterinarioId())
                .orElseThrow(() -> new EntityNotFoundException("No existe el veterinario con ID: " + request.getVeterinarioId()));

        // 4. Comprobar que el veterinario no tenga otra cita exactamente en ese horario
        if (citaRepository.existsByVeterinarioIdAndFechaHora(veterinario.getId(), request.getFechaHora())) {
            throw new IllegalArgumentException("El veterinario ya tiene otra cita agendada exactamente en ese horario.");
        }

        // 5. Construir y guardar la cita
        Cita nuevaCita = new Cita();
        nuevaCita.setFechaHora(request.getFechaHora());
        nuevaCita.setMotivo(request.getMotivo());
        nuevaCita.setMascota(mascota);
        nuevaCita.setVeterinario(veterinario);

        Cita citaGuardada = citaRepository.save(nuevaCita);

        return mapearADTO(citaGuardada);
    }

    @Transactional(readOnly = true)
    public List<CitaDTO> listarPorVeterinario(Long veterinarioId) {
        if (!veterinarioRepository.existsById(veterinarioId)) {
            throw new EntityNotFoundException("No existe el veterinario con ID: " + veterinarioId);
        }
        return citaRepository.findByVeterinarioId(veterinarioId)
                .stream()
                .map(this::mapearADTO)
                .toList();
    }

    private CitaDTO mapearADTO(Cita cita) {
        return new CitaDTO(
                cita.getId(),
                cita.getFechaHora(),
                cita.getMotivo(),
                cita.getMascota(),
                cita.getMascota().getPropietario(),
                cita.getVeterinario()
        );
    }

    @Transactional(readOnly = true)
    public List<CitaDTO> listarTodas() {
        return citaRepository.findAll()
                .stream()
                .map(this::mapearADTO)
                .toList();
    }

}
