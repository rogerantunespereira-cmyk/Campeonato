
package com.example.campeonato.controller;

import com.example.campeonato.dto.response.BuscaResultadoDTO;
import com.example.campeonato.service.BuscaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/busca")
public class BuscaController {

    private final BuscaService buscaService;

    // Construtor
    public BuscaController(BuscaService buscaService) {
        this.buscaService = buscaService;
    }

    // Faz uma pesquisa geral de times e jogadores
    @GetMapping
    public ResponseEntity<?> buscar(
            @RequestParam(name = "q", required = false) String termo) {

        try {

            List<BuscaResultadoDTO> resultados =
                    buscaService.buscar(termo);

            return ResponseEntity.ok(resultados);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
