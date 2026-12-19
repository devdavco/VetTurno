package com.huellitas.veterinaria.controller;

import com.huellitas.veterinaria.dto.PropietarioDTO;
import com.huellitas.veterinaria.dto.PropietarioRequest;
import com.huellitas.veterinaria.dto.VeterinarioDTO;
import com.huellitas.veterinaria.dto.VeterinarioRequest;
import com.huellitas.veterinaria.model.Propietario;
import com.huellitas.veterinaria.model.Veterinario;
import com.huellitas.veterinaria.service.VeterinarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/veterinarios")
public class VeterinarioController {
    private final VeterinarioService veterinarioService;

    public VeterinarioController(VeterinarioService veterinarioService) {
        this.veterinarioService = veterinarioService;
    }

    @GetMapping
    public List<VeterinarioDTO> listarVeterinarios(){
        return veterinarioService.listarVeterinarios()
                .stream()
                .map(VeterinarioDTO::new)
                .toList();
    }
    @PostMapping
    public ResponseEntity<VeterinarioDTO> crearVeterinario(@Valid @RequestBody VeterinarioRequest req){

        Veterinario vet = new Veterinario();
        vet.setNombre(req.getNombre());
        vet.setEspecialidad(req.getEspecialidad());
        Veterinario guardado = veterinarioService.agregarVeterinario(vet);
        return ResponseEntity.status(HttpStatus.CREATED).body(new VeterinarioDTO(guardado));

    }

}
