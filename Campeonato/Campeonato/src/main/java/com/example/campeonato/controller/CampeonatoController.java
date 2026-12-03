package com.example.campeonato.controller;

import com.example.campeonato.model.Campeonato;
import com.example.campeonato.repository.CampeonatoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/campeonatos")
public class CampeonatoController {

    private final CampeonatoRepository campeonatoRepository;

    public CampeonatoController(CampeonatoRepository campeonatoRepository) {
        this.campeonatoRepository = campeonatoRepository;
    }

    // O que lista todos os campeonatos
    @GetMapping
    public ResponseEntity<List<Campeonato>> listarTodos() {
        return ResponseEntity.ok(campeonatoRepository.findAll());
    }

    // O que busca um campeonato pelo ID
    @GetMapping("/{id}")
    public ResponseEntity<Campeonato> buscarPorId(@PathVariable Integer id) {

        Campeonato campeonato = campeonatoRepository.findById(id).orElse(null);

        if (campeonato == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(campeonato);
    }

    // O que cadastra um campeonato
    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Campeonato campeonato) {

        // Nosso sistema permite somente um campeonato
        if (campeonatoRepository.count() > 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Já existe um campeonato cadastrado.");
        }

        String erro = validar(campeonato);

        if (erro != null) {
            return ResponseEntity.badRequest().body(erro);
        }

        Campeonato salvo = campeonatoRepository.save(campeonato);

        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    // Atualizar o campeonato
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Integer id,
            @RequestBody Campeonato dados) {

        Campeonato campeonato = campeonatoRepository.findById(id).orElse(null);

        if (campeonato == null) {
            return ResponseEntity.notFound().build();
        }

        String erro = validar(dados);

        if (erro != null) {
            return ResponseEntity.badRequest().body(erro);
        }

        campeonato.setNome(dados.getNome());
        campeonato.setAno(dados.getAno());
        campeonato.setFormato(dados.getFormato());
        campeonato.setStatus(dados.getStatus());
        campeonato.setDataInicio(dados.getDataInicio());
        campeonato.setDataFim(dados.getDataFim());

        Campeonato atualizado = campeonatoRepository.save(campeonato);

        return ResponseEntity.ok(atualizado);
    }

    // Validação dos dados
    private String validar(Campeonato campeonato) {

        if (campeonato.getNome() == null ||
                campeonato.getNome().isBlank()) {
            return "O nome do campeonato é obrigatório.";
        }

        if (campeonato.getAno() == null ||
                campeonato.getAno() <= 0) {
            return "Informe um ano válido.";
        }

        if (campeonato.getFormato() == null ||
                campeonato.getFormato().isBlank()) {
            return "O formato do campeonato é obrigatório.";
        }

        if (campeonato.getStatus() == null ||
                campeonato.getStatus().isBlank()) {
            return "O status do campeonato é obrigatório.";
        }

        if (campeonato.getDataInicio() != null &&
                campeonato.getDataFim() != null &&
                campeonato.getDataFim().isBefore(campeonato.getDataInicio())) {
            return "A data final não pode ser anterior à data inicial.";
        }

        return null;
    }
}
