package com.huellitas.veterinaria.repository;

import com.huellitas.veterinaria.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findByMascotaId(Long mascotaId);

    List<Cita> findByVeterinarioIdAndFechaHoraAfter(Long veterinarioId, LocalDateTime fecha);
}