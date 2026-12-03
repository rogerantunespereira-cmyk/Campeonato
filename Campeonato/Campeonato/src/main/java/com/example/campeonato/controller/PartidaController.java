
package com.example.campeonato.controller;

import com.example.campeonato.dto.request.FinalizarPartidaDTO;
import com.example.campeonato.dto.response.PartidaResultadoDTO;
import com.example.campeonato.service.PartidaService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

@RestController
@CrossOrigin
@RequestMapping("/api/partidas")
public class PartidaController {

    private final PartidaService partidaService;

    // Construtor
    public PartidaController(PartidaService partidaService) {
        this.partidaService = partidaService;
    }

    // Finaliza uma partida e registrar seus gols
    @PostMapping("/{id}/finalizar")
    public ResponseEntity<?> finalizarPartida(
            @PathVariable Integer id,
            @RequestBody FinalizarPartidaDTO dados) {

        try {

            PartidaResultadoDTO resultado =
                    partidaService.finalizarPartida(id, dados);

            return ResponseEntity.ok(resultado);

        } catch (NoSuchElementException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (IllegalStateException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }
}

