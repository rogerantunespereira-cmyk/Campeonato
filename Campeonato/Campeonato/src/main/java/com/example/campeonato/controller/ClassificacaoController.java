
package com.example.campeonato.controller;

import com.example.campeonato.dto.response.ClassificacaoDTO;
import com.example.campeonato.service.ClassificacaoService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/classificacao")
public class ClassificacaoController {

    private final ClassificacaoService classificacaoService;

    // O Construtor
    public ClassificacaoController(
            ClassificacaoService classificacaoService) {

        this.classificacaoService = classificacaoService;
    }

    // Isso consulta classificação do campeonato
    @GetMapping
    public ResponseEntity<List<ClassificacaoDTO>> listarClassificacao() {

        List<ClassificacaoDTO> classificacao =
                classificacaoService.calcularClassificacao();

        return ResponseEntity.ok(classificacao);
    }
}

