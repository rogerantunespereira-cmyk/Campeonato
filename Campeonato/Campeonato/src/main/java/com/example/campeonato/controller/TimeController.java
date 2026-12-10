
package com.example.campeonato.controller;

import com.example.campeonato.model.Time;
import com.example.campeonato.model.Jogador;

import com.example.campeonato.service.TimeService;
import com.example.campeonato.service.JogadorService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Map;

@RestController
@RequestMapping("/api/times")
public class TimeController {

    private final TimeService timeService;
    private final JogadorService jogadorService;

    public TimeController(
            TimeService timeService,
            JogadorService jogadorService) {

        this.timeService = timeService;
        this.jogadorService = jogadorService;
    }

    // Lista os cinco clubes do campeonato.
    @GetMapping
    public List<Time> listarTimes() {

        return timeService.listarTimes();
    }

    // Busca um clube pelo ID.
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarTime(
            @PathVariable Integer id) {

        try {

            return ResponseEntity.ok(
                timeService.buscarPorId(id)
            );

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // Lista todos os jogadores de uma equipe.
    @GetMapping("/{id}/jogadores")
    public ResponseEntity<?> listarJogadoresDoTime(
            @PathVariable Integer id) {

        try {

            // Verifica se o clube existe.
            timeService.buscarPorId(id);

            // Busca os jogadores vinculados a ele.
            List<Jogador> jogadores =
                    jogadorService.listarPorTime(id);

            return ResponseEntity.ok(jogadores);

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }
}
