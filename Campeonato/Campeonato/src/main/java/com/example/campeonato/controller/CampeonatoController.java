
package com.example.campeonato.controller;

import com.example.campeonato.model.Campeonato;
import com.example.campeonato.service.CampeonatoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/campeonatos")
public class CampeonatoController {

    private final CampeonatoService campeonatoService;

    public CampeonatoController(
            CampeonatoService campeonatoService) {

        this.campeonatoService = campeonatoService;
    }

    // Lista os campeonatos cadastrados.
    @GetMapping
    public ResponseEntity<List<Campeonato>> listarTodos() {

        return ResponseEntity.ok(
            campeonatoService.listarTodos()
        );
    }

    // Busca um campeonato pelo ID.
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @PathVariable Integer id) {

        try {

            return ResponseEntity.ok(
                campeonatoService.buscarPorId(id)
            );

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // Cadastra o único campeonato permitido.
    @PostMapping
    public ResponseEntity<?> cadastrar(
            @RequestBody Campeonato campeonato) {

        try {

            Campeonato salvo =
                    campeonatoService.cadastrar(campeonato);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(salvo);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));

        } catch (IllegalStateException e) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // Atualiza o campeonato.
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Integer id,
            @RequestBody Campeonato dados) {

        try {

            Campeonato atualizado =
                    campeonatoService.atualizar(id, dados);

            return ResponseEntity.ok(atualizado);

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));
        }
    }
}
