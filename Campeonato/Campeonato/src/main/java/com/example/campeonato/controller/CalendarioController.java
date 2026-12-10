
package com.example.campeonato.controller;

import com.example.campeonato.dto.request.GerarCalendarioRequestDTO;
import com.example.campeonato.model.Partida;
import com.example.campeonato.service.CalendarioService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/calendarios")
public class CalendarioController {

    private final CalendarioService calendarioService;

    public CalendarioController(
            CalendarioService calendarioService) {

        this.calendarioService = calendarioService;
    }

    // Gera as vinte partidas do campeonato.
    @PostMapping("/campeonatos/{campeonatoId}/gerar")
    public ResponseEntity<Map<String, Object>> gerarCalendario(
            @PathVariable Integer campeonatoId,
            @RequestBody(required = false)
            GerarCalendarioRequestDTO dados) {

        // Verifica se os dados foram enviados.
        if (dados == null) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                        "erro",
                        "Informe a data da primeira rodada."
                    ));
        }

        try {

            List<Partida> partidas =
                    calendarioService.gerarCalendario(
                        campeonatoId,
                        dados.getDataPrimeiraRodada()
                    );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                        "mensagem",
                        "Calendário gerado com sucesso.",
                        "totalPartidas",
                        partidas.size()
                    ));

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
