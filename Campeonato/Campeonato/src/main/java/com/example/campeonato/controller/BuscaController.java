
package com.example.campeonato.controller;

import com.example.campeonato.dto.response.BuscaResultadoDTO;
import com.example.campeonato.service.BuscaService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/api/busca")
public class BuscaController {

    private final BuscaService buscaService;

    public BuscaController(BuscaService buscaService) {
        this.buscaService = buscaService;
    }

    // Realiza uma pesquisa geral de times e jogadores.
    @GetMapping
    public ResponseEntity<?> buscar(
            @RequestParam(name = "q", required = false) String termo) {

        try {

            List<BuscaResultadoDTO> resultados =
                    buscaService.buscar(termo);

            return ResponseEntity.ok(resultados);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));

        } catch (IllegalStateException e) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", e.getMessage()));
        }
    }
}
