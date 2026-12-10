
package com.example.campeonato.service;

import com.example.campeonato.dto.response.BuscaResultadoDTO;

import com.example.campeonato.model.Campeonato;
import com.example.campeonato.model.Jogador;
import com.example.campeonato.model.Time;

import com.example.campeonato.repository.CampeonatoRepository;
import com.example.campeonato.repository.JogadorRepository;
import com.example.campeonato.repository.TimeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class BuscaService {

    private final CampeonatoRepository campeonatoRepository;
    private final TimeRepository timeRepository;
    private final JogadorRepository jogadorRepository;

    public BuscaService(
            CampeonatoRepository campeonatoRepository,
            TimeRepository timeRepository,
            JogadorRepository jogadorRepository) {

        this.campeonatoRepository = campeonatoRepository;
        this.timeRepository = timeRepository;
        this.jogadorRepository = jogadorRepository;
    }

    // Realiza uma pesquisa geral de times e jogadores.
    @Transactional(readOnly = true)
    public List<BuscaResultadoDTO> buscar(String termo) {

        // Verifica se a pesquisa foi informada.
        if (termo == null || termo.isBlank()) {
            return new ArrayList<>();
        }

        // Remove espaços desnecessários.
        String pesquisa = termo.trim();

        // Exige pelo menos dois caracteres.
        if (pesquisa.length() < 2) {
            throw new IllegalArgumentException(
                "Digite pelo menos dois caracteres para pesquisar."
            );
        }

        // Busca o único campeonato cadastrado.
        List<Campeonato> campeonatos =
                campeonatoRepository.findAll();

        if (campeonatos.isEmpty()) {
            return new ArrayList<>();
        }

        if (campeonatos.size() != 1) {
            throw new IllegalStateException(
                "O sistema precisa possuir exatamente um campeonato."
            );
        }

        Integer campeonatoId = campeonatos.get(0).getId();

        List<BuscaResultadoDTO> resultados =
                new ArrayList<>();

        // Busca somente os times do campeonato.
        List<Time> times =
                timeRepository.findByCampeonato_IdOrderByNomeAsc(
                    campeonatoId
                );

        String pesquisaNormalizada =
                pesquisa.toLowerCase(Locale.ROOT);

        // Filtra times pelo nome ou pela sigla.
        for (Time time : times) {

            boolean encontrouNome =
                    time.getNome() != null
                    && time.getNome()
                        .toLowerCase(Locale.ROOT)
                        .contains(pesquisaNormalizada);

            boolean encontrouSigla =
                    time.getSigla() != null
                    && time.getSigla()
                        .toLowerCase(Locale.ROOT)
                        .contains(pesquisaNormalizada);

            if (encontrouNome || encontrouSigla) {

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
        }

        // Busca somente jogadores dos times do campeonato.
        List<Jogador> jogadores =
                jogadorRepository
                    .findTop10ByTime_Campeonato_IdAndNomeContainingIgnoreCaseOrderByNomeAsc(
                        campeonatoId,
                        pesquisa
                    );

        // Adiciona os jogadores encontrados.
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

        // Ordena os resultados alfabeticamente.
        resultados.sort(
            Comparator.comparing(
                BuscaResultadoDTO::getNome,
                String.CASE_INSENSITIVE_ORDER
            )
            .thenComparing(BuscaResultadoDTO::getTipo)
        );

        return resultados;
    }

    // Monta informações adicionais do time.
    private String montarDetalhesTime(Time time) {

        List<String> detalhes = new ArrayList<>();

        if (time.getSigla() != null
                && !time.getSigla().isBlank()) {

            detalhes.add(time.getSigla());
        }

        if (time.getCidade() != null
                && !time.getCidade().isBlank()) {

            detalhes.add(time.getCidade());
        }

        return String.join(" • ", detalhes);
    }

    // Monta informações adicionais do jogador.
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
