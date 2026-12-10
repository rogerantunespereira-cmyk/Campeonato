
package com.example.campeonato.controller;

import com.example.campeonato.dto.request.FinalizarPartidaDTO;
import com.example.campeonato.dto.response.PartidaResultadoDTO;
import com.example.campeonato.dto.response.PartidaConsultaDTO;
import com.example.campeonato.service.PartidaService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@CrossOrigin
@RequestMapping("/api/partidas")
public class PartidaController {

    private final PartidaService partidaService;

    public PartidaController(PartidaService partidaService) {
        this.partidaService = partidaService;
    }

    // Lista todas as partidas.
    @GetMapping
    public ResponseEntity<List<PartidaConsultaDTO>> listarPartidas() {

        return ResponseEntity.ok(
            partidaService.listarPartidas()
        );
    }

    // Busca uma partida pelo ID.
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPartida(
            @PathVariable Integer id) {

        try {

            return ResponseEntity.ok(
                partidaService.buscarPartidaPorId(id)
            );

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // Lista as partidas de uma rodada.
    @GetMapping("/rodada/{rodada}")
    public ResponseEntity<?> listarPorRodada(
            @PathVariable Integer rodada) {

        try {

            List<PartidaConsultaDTO> partidas =
                    partidaService.listarPartidasPorRodada(rodada);

            return ResponseEntity.ok(partidas);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // Lista as partidas de uma equipe.
    @GetMapping("/time/{timeId}")
    public ResponseEntity<?> listarPorTime(
            @PathVariable Integer timeId) {

        try {

            List<PartidaConsultaDTO> partidas =
                    partidaService.listarPartidasPorTime(timeId);

            return ResponseEntity.ok(partidas);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // Finaliza uma partida e registra seus gols.
    @PostMapping("/{id}/finalizar")
    public ResponseEntity<?> finalizarPartida(
            @PathVariable Integer id,
            @RequestBody FinalizarPartidaDTO dados) {

        try {

            PartidaResultadoDTO resultado =
                    partidaService.finalizarPartida(id, dados);

            return ResponseEntity.ok(resultado);

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));

        } catch (IllegalStateException e) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", e.getMessage()));
        }
    }
}
