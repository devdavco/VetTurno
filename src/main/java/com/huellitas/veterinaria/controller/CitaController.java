package com.huellitas.veterinaria.controller;

import com.huellitas.veterinaria.dto.CitaDTO;
import com.huellitas.veterinaria.dto.CitaRequest;
import com.huellitas.veterinaria.service.CitaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    // 1. Endpoint para agendar una cita
    @PostMapping
    public ResponseEntity<CitaDTO> agendarCita(@Valid @RequestBody CitaRequest request) {
        CitaDTO nuevaCita = citaService.crearCita(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCita);
    }

    // 2. Endpoint para listar toda la agenda
    @GetMapping
    public ResponseEntity<List<CitaDTO>> listarTodaLaAgenda() {
        return ResponseEntity.ok(citaService.listarTodas());
    }

    // 3. Endpoint para filtrar citas por veterinario
    @GetMapping("/veterinario/{veterinarioId}")
    public ResponseEntity<List<CitaDTO>> listarPorVeterinario(@PathVariable Long veterinarioId) {
        return ResponseEntity.ok(citaService.listarPorVeterinario(veterinarioId));
    }
}
