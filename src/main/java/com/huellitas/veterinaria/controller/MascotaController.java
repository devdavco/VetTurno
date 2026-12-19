package com.huellitas.veterinaria.controller;

import com.huellitas.veterinaria.dto.MascotaDTO;
import com.huellitas.veterinaria.dto.MascotaRequest;
import com.huellitas.veterinaria.dto.PropietarioDTO;
import com.huellitas.veterinaria.dto.PropietarioRequest;
import com.huellitas.veterinaria.model.Mascota;
import com.huellitas.veterinaria.model.Propietario;
import com.huellitas.veterinaria.service.MascotaService;
import com.huellitas.veterinaria.service.PropietarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/mascotas")
public class MascotaController {
    private final MascotaService mascotaService;
    private final PropietarioService propietarioService;

    public MascotaController(MascotaService mascotaService, PropietarioService propietarioService) {
        this.mascotaService = mascotaService;
        this.propietarioService = propietarioService;
    }

    @GetMapping
    public List<MascotaDTO> listarMascotas() {

        return mascotaService.listarMascotas()
                .stream()
                .map(MascotaDTO::new)
                .toList();
    }
    @PostMapping
    public ResponseEntity<MascotaDTO> crearMascota(@Valid @RequestBody MascotaRequest req) {
        Mascota m = new Mascota();
        m.setNombre(req.getNombre());
        m.setEspecie(req.getEspecie());
        m.setRaza(req.getRaza());
        Propietario p = new Propietario();
        p.setId(req.getPropietarioId());
        m.setPropietario(p);
        Mascota guardado = mascotaService.agregarMascota(m);
        return ResponseEntity.status(HttpStatus.CREATED).body(new MascotaDTO(guardado));

    }


}
