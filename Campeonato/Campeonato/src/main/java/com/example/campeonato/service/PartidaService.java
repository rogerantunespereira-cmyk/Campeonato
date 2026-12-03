
package com.example.campeonato.service;

import com.example.campeonato.dto.request.FinalizarPartidaDTO;
import com.example.campeonato.dto.request.GolPartidaRequestDTO;
import com.example.campeonato.dto.response.PartidaResultadoDTO;

import com.example.campeonato.model.Gol;
import com.example.campeonato.model.Jogador;
import com.example.campeonato.model.Partida;
import com.example.campeonato.model.Time;

import com.example.campeonato.repository.GolRepository;
import com.example.campeonato.repository.JogadorRepository;
import com.example.campeonato.repository.PartidaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import java.util.NoSuchElementException;

@Service
public class PartidaService {

    private final PartidaRepository partidaRepository;
    private final JogadorRepository jogadorRepository;
    private final GolRepository golRepository;

    // Construtor
    public PartidaService(
            PartidaRepository partidaRepository,
            JogadorRepository jogadorRepository,
            GolRepository golRepository) {

        this.partidaRepository = partidaRepository;
        this.jogadorRepository = jogadorRepository;
        this.golRepository = golRepository;
    }

    // Finaliza uma partida e registra seus gols
    @Transactional
    public PartidaResultadoDTO finalizarPartida(
            Integer idPartida,
            FinalizarPartidaDTO dados) {

        // Busca a partida
        Partida partida = partidaRepository.findById(idPartida)
                .orElseThrow(() ->
                 new NoSuchElementException(
                    "Partida não encontrada.")
            );

        // Verifica se os dados foram enviados ao sistema
        if (dados == null || dados.getGols() == null) {
            throw new IllegalArgumentException(
                "Informe a lista de gols da partida."
            );
        }

        // Verifica o status atual da partida
        if ("FINALIZADA".equalsIgnoreCase(partida.getStatus())) {
            throw new IllegalStateException(
                "Essa partida já foi finalizada."
            );
        }

        if (!"AGENDADA".equalsIgnoreCase(partida.getStatus())
                && !"EM_ANDAMENTO".equalsIgnoreCase(partida.getStatus())) {

            throw new IllegalStateException(
                "Somente partidas agendadas ou em andamento podem ser finalizadas."
            );
        }

        // Verifica se os times são diferentes
        Time mandante = partida.getTimeMandante();
        Time visitante = partida.getTimeVisitante();

        if (Objects.equals(mandante.getId(), visitante.getId())) {
            throw new IllegalStateException(
                "O mandante e o visitante não podem ser o mesmo time."
            );
        }

        // Impede a duplicação de gols
        if (golRepository.existsByPartida_Id(idPartida)) {
            throw new IllegalStateException(
                "Essa partida já possui gols registrados."
            );
        }

        int golsMandante = 0;
        int golsVisitante = 0;

        List<Gol> golsParaSalvar = new ArrayList<>();

        // Percorre todos os gols informados
        for (GolPartidaRequestDTO dado : dados.getGols()) {

            if (dado == null) {
                throw new IllegalArgumentException(
                    "Existe um registro de gol inválido."
                );
            }

            // Valida o minuto
            if (dado.getMinuto() == null
                    || dado.getMinuto() < 1
                    || dado.getMinuto() > 120) {

                throw new IllegalArgumentException(
                    "O minuto do gol deve estar entre 1 e 120."
                );
            }

            // Valida os acréscimos
            if (dado.getAcrescimos() != null
                    && (dado.getAcrescimos() < 0
                    || dado.getAcrescimos() > 30)) {

                throw new IllegalArgumentException(
                    "Os acréscimos devem estar entre 0 e 30."
                );
            }

            // Verifica se o jogador que marcou o gol foi informado no sistema
            if (dado.getJogadorId() == null) {
                throw new IllegalArgumentException(
                    "O jogador responsável pelo gol é obrigatório."
                );
            }

            // Busca o jogador que está no banco
            Jogador jogador = jogadorRepository
                    .findById(dado.getJogadorId())
                    .orElseThrow(() ->
                        new IllegalArgumentException(
                            "Jogador não encontrado: " + dado.getJogadorId()
                        )
                    );

            Time timeJogador = jogador.getTime();

            if (timeJogador == null) {
                throw new IllegalStateException(
                    "O jogador não possui um time cadastrado."
                );
            }

            boolean pertenceMandante =
                    Objects.equals(
                        timeJogador.getId(),
                        mandante.getId()
                    );

            boolean pertenceVisitante =
                    Objects.equals(
                        timeJogador.getId(),
                        visitante.getId()
                    );

            // Verifica se o jogador pertence a pelo menos um dos times
            if (!pertenceMandante && !pertenceVisitante) {
                throw new IllegalArgumentException(
                    "O jogador não pertence a nenhum dos times dessa partida."
                );
            }

            // Calcula o placar (considerando os gols contra)
            if (pertenceMandante) {

                if (dado.isGolContra()) {
                    golsVisitante++;
                } else {
                    golsMandante++;
                }

            } else {

                if (dado.isGolContra()) {
                    golsMandante++;
                } else {
                    golsVisitante++;
                }
            }

            // Cria o registro do gol
            Gol gol = new Gol();

            gol.setMinuto(dado.getMinuto());
            gol.setAcrescimos(dado.getAcrescimos());
            gol.setGolContra(dado.isGolContra());
            gol.setJogador(jogador);
            gol.setPartida(partida);

            golsParaSalvar.add(gol);
        }

        // Define o resultado calculado da partida
        partida.setGolsMandante(golsMandante);
        partida.setGolsVisitante(golsVisitante);

        // Finaliza a partida
        partida.setStatus("FINALIZADA");

        // Salva todos os gols
        if (!golsParaSalvar.isEmpty()) {
            golRepository.saveAll(golsParaSalvar);
        }

        // Salva o resultado da partida
        partidaRepository.save(partida);

        // Retorna os dados organizados
        return new PartidaResultadoDTO(
            partida.getId(),
            partida.getRodada(),
            mandante.getNome(),
            visitante.getNome(),
            golsMandante,
            golsVisitante,
            partida.getStatus()
        );
    }
}

