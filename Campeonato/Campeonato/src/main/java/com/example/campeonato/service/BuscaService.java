
package com.example.campeonato.service;

import com.example.campeonato.dto.response.BuscaResultadoDTO;

import com.example.campeonato.model.Jogador;
import com.example.campeonato.model.Time;

import com.example.campeonato.repository.JogadorRepository;
import com.example.campeonato.repository.TimeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class BuscaService {

    private final TimeRepository timeRepository;
    private final JogadorRepository jogadorRepository;

    // Construtor
    public BuscaService(
            TimeRepository timeRepository,
            JogadorRepository jogadorRepository) {

        this.timeRepository = timeRepository;
        this.jogadorRepository = jogadorRepository;
    }

    // Faz uma pesquisa geral de times e jogadores
    @Transactional(readOnly = true)
    public List<BuscaResultadoDTO> buscar(String termo) {

        // Verifica se a pesquisa foi informada
        if (termo == null || termo.isBlank()) {
            return new ArrayList<>();
        }

        // Remove espaços desnecessários
        String pesquisa = termo.trim();

        // Exige pelo menos dois caracteres
        if (pesquisa.length() < 2) {
            throw new IllegalArgumentException(
                "Digite pelo menos dois caracteres para pesquisar."
            );
        }

        List<BuscaResultadoDTO> resultados = new ArrayList<>();

        // Busca os times pelo seu nome ou sigla
        List<Time> times = timeRepository
                .findTop10ByNomeContainingIgnoreCaseOrSiglaContainingIgnoreCaseOrderByNomeAsc(
                    pesquisa,
                    pesquisa
                );

        // Adiciona os times encontrados
        for (Time time : times) {

            String detalhe = montarDetalhesTime(time);

            resultados.add(
                new BuscaResultadoDTO(
                    "TIME",
                    time.getId(),
                    time.getNome(),
                    detalhe
                )
            );
        }

        // Busca os jogadores pelo seu nome
        List<Jogador> jogadores = jogadorRepository
                .findTop10ByNomeContainingIgnoreCaseOrderByNomeAsc(
                    pesquisa
                );

        // Adiciona os jogadores encontrados
        for (Jogador jogador : jogadores) {

            String detalhe = montarDetalhesJogador(jogador);

            resultados.add(
                new BuscaResultadoDTO(
                    "JOGADOR",
                    jogador.getId(),
                    jogador.getNome(),
                    detalhe
                )
            );
        }

        // Organiza todos os resultados em ordem alfabética pelo nome e depois pelo tipo
        resultados.sort(
            Comparator.comparing(
                BuscaResultadoDTO::getNome,
                String.CASE_INSENSITIVE_ORDER
            )
            .thenComparing(BuscaResultadoDTO::getTipo)
        );

        return resultados;
    }

    // Monta informações adicionais do time
    private String montarDetalhesTime(Time time) {

        List<String> detalhes = new ArrayList<>();

        if (time.getSigla() != null && !time.getSigla().isBlank()) {
            detalhes.add(time.getSigla());
        }

        if (time.getCidade() != null && !time.getCidade().isBlank()) {
            detalhes.add(time.getCidade());
        }

        return String.join(" • ", detalhes);
    }

    // Monta informações adicionais do jogador
    private String montarDetalhesJogador(Jogador jogador) {

        List<String> detalhes = new ArrayList<>();

        if (jogador.getPosicao() != null
                && !jogador.getPosicao().isBlank()) {
            detalhes.add(jogador.getPosicao());
        }

        if (jogador.getTime() != null) {
            detalhes.add(jogador.getTime().getNome());
        }

        return String.join(" • ", detalhes);
    }
}
