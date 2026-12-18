package com.huellitas.veterinaria.repository;

import com.huellitas.veterinaria.model.Propietario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PropietarioRepository extends JpaRepository<Propietario, Long> {

    Optional<Propietario> findByEmail(String email);
}
