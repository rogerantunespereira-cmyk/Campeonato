
package com.example.campeonato.controller;

import com.example.campeonato.dto.response.ArtilheiroDTO;
import com.example.campeonato.service.ArtilhariaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/artilheiros")
public class ArtilhariaController {

    private final ArtilhariaService artilhariaService;

    // Construtor
    public ArtilhariaController(
            ArtilhariaService artilhariaService) {

        this.artilhariaService = artilhariaService;
    }

    // Isso consulta artilharia do campeonato
    @GetMapping
    public ResponseEntity<List<ArtilheiroDTO>> listarArtilheiros() {

        List<ArtilheiroDTO> artilheiros =
                artilhariaService.calcularArtilharia();

        return ResponseEntity.ok(artilheiros);
    }
}

