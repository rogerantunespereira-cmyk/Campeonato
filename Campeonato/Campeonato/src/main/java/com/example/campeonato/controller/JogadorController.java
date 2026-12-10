
package com.example.campeonato.controller;

import com.example.campeonato.dto.request.JogadorRequestDTO;
import com.example.campeonato.model.Jogador;
import com.example.campeonato.service.JogadorService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/jogadores")
public class JogadorController {

    private final JogadorService jogadorService;

    public JogadorController(JogadorService jogadorService) {
        this.jogadorService = jogadorService;
    }

    // ==========================================
    // CONSULTAS
    // ==========================================

    // Lista todos os jogadores.
    @GetMapping
    public List<Jogador> listarJogadores() {

        return jogadorService.listarJogadores();
    }

    // Busca um jogador pelo ID.
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarJogador(
            @PathVariable Integer id) {

        try {

            return ResponseEntity.ok(
                jogadorService.buscarPorId(id)
            );

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // Lista os jogadores de uma equipe.
    @GetMapping("/time/{timeId}")
    public ResponseEntity<?> listarPorTime(
            @PathVariable Integer timeId) {

        try {

            return ResponseEntity.ok(
                jogadorService.listarPorTime(timeId)
            );

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // ==========================================
    // CADASTRO
    // ==========================================

    // Cadastra um jogador.
    @PostMapping
    public ResponseEntity<?> criarJogador(
            @RequestBody JogadorRequestDTO dados) {

        try {

            Jogador jogador =
                    jogadorService.criarJogador(dados);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(jogador);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // ==========================================
    // ATUALIZAÇÃO
    // ==========================================

    // Atualiza um jogador.
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarJogador(
            @PathVariable Integer id,
            @RequestBody JogadorRequestDTO dados) {

        try {

            Jogador jogador =
                    jogadorService.atualizarJogador(id, dados);

            return ResponseEntity.ok(jogador);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // ==========================================
    // EXCLUSÃO
    // ==========================================

    // Exclui um jogador.
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluirJogador(
            @PathVariable Integer id) {

        try {

            jogadorService.excluirJogador(id);

            return ResponseEntity.noContent().build();

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));

        } catch (IllegalStateException e) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", e.getMessage()));
        }
    }
}
