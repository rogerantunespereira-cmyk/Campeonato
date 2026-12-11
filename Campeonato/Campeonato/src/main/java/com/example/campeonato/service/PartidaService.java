
package com.example.campeonato.service;

import com.example.campeonato.config.RegrasCampeonato;

import com.example.campeonato.dto.request.FinalizarPartidaDTO;
import com.example.campeonato.dto.request.GolPartidaRequestDTO;

import com.example.campeonato.dto.response.PartidaResultadoDTO;
import com.example.campeonato.dto.response.PartidaConsultaDTO;

import com.example.campeonato.model.Gol;
import com.example.campeonato.model.Jogador;
import com.example.campeonato.model.Partida;
import com.example.campeonato.model.Time;

import com.example.campeonato.repository.GolRepository;
import com.example.campeonato.repository.JogadorRepository;
import com.example.campeonato.repository.PartidaRepository;
import com.example.campeonato.repository.TimeRepository;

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
    private final TimeRepository timeRepository;

    // Construtor
    public PartidaService(
            PartidaRepository partidaRepository,
            JogadorRepository jogadorRepository,
            GolRepository golRepository,
            TimeRepository timeRepository) {

        this.partidaRepository = partidaRepository;
        this.jogadorRepository = jogadorRepository;
        this.golRepository = golRepository;
        this.timeRepository = timeRepository;
    }

    // CONSULTAS DE PARTIDAS

    // Lista todas as partidas em ordem de rodada.
    @Transactional(readOnly = true)
    public List<PartidaConsultaDTO> listarPartidas() {

        List<Partida> partidas =
                partidaRepository.findAllByOrderByRodadaAscDataHoraAsc();

        return partidas.stream()
                .map(this::converterParaDTO)
                .toList();
    }

    // Busca uma partida pelo ID.
    @Transactional(readOnly = true)
    public PartidaConsultaDTO buscarPartidaPorId(Integer id) {

        Partida partida = partidaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                    "Partida não encontrada."
                ));

        return converterParaDTO(partida);
    }

    // Lista as partidas de determinada rodada.
    @Transactional(readOnly = true)
    public List<PartidaConsultaDTO> listarPartidasPorRodada(
            Integer rodada) {

        if (rodada == null
                || rodada < 1
                || rodada > RegrasCampeonato.QUANTIDADE_RODADAS) {

            throw new IllegalArgumentException(
                "A rodada deve estar entre 1 e "
                + RegrasCampeonato.QUANTIDADE_RODADAS + "."
            );
        }

        List<Partida> partidas =
                partidaRepository.findByRodadaOrderByDataHoraAsc(rodada);

        return partidas.stream()
                .map(this::converterParaDTO)
                .toList();
    }

    // Lista as partidas de uma equipe.
    @Transactional(readOnly = true)
    public List<PartidaConsultaDTO> listarPartidasPorTime(
            Integer timeId) {

        if (timeId == null) {
            throw new IllegalArgumentException(
                "O ID do time deve ser informado."
            );
        }

        // Verifica se o time existe.
        if (!timeRepository.existsById(timeId)) {
            throw new NoSuchElementException(
                "Time não encontrado."
            );
        }

        List<Partida> partidas =
                partidaRepository
                    .findByTimeMandante_IdOrTimeVisitante_IdOrderByRodadaAscDataHoraAsc(
                        timeId,
                        timeId
                    );

        return partidas.stream()
                .map(this::converterParaDTO)
                .toList();
    }

    // Converte uma partida em DTO para enviar ao Front-End.
    private PartidaConsultaDTO converterParaDTO(Partida partida) {

        Time mandante = partida.getTimeMandante();
        Time visitante = partida.getTimeVisitante();

        String nomeEstadio = partida.getEstadio() != null
                ? partida.getEstadio().getNomeEstadio()
                : null;

        return new PartidaConsultaDTO(
            partida.getId(),
            partida.getRodada(),
            partida.getDataHora(),

            mandante.getId(),
            mandante.getNome(),

            visitante.getId(),
            visitante.getNome(),

            partida.getGolsMandante(),
            partida.getGolsVisitante(),

            nomeEstadio,
            partida.getStatus()
        );
    }


    // FINALIZAÇÃO DE PARTIDAS

    // Finaliza uma partida e registra seus gols.
    @Transactional
    public PartidaResultadoDTO finalizarPartida(
            Integer idPartida,
            FinalizarPartidaDTO dados) {

        // Busca a partida.
        Partida partida = partidaRepository.findById(idPartida)
                .orElseThrow(() ->
                    new NoSuchElementException(
                        "Partida não encontrada."
                    )
                );

        // Verifica se os dados foram enviados.
        if (dados == null || dados.getGols() == null) {
            throw new IllegalArgumentException(
                "Informe a lista de gols da partida."
            );
        }

        // Verifica o status atual.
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

        // Verifica se os times são diferentes.
        Time mandante = partida.getTimeMandante();
        Time visitante = partida.getTimeVisitante();

        if (Objects.equals(mandante.getId(), visitante.getId())) {
            throw new IllegalStateException(
                "O mandante e o visitante não podem ser o mesmo time."
            );
        }

        // Impede a duplicação de gols.
        if (golRepository.existsByPartida_Id(idPartida)) {
            throw new IllegalStateException(
                "Essa partida já possui gols registrados."
            );
        }

        int golsMandante = 0;
        int golsVisitante = 0;

        List<Gol> golsParaSalvar = new ArrayList<>();

        // Percorre todos os gols informados.
        for (GolPartidaRequestDTO dado : dados.getGols()) {

            if (dado == null) {
                throw new IllegalArgumentException(
                    "Existe um registro de gol inválido."
                );
            }

            // Valida o minuto.
            if (dado.getMinuto() == null
                    || dado.getMinuto() < 1
                    || dado.getMinuto() > 120) {

                throw new IllegalArgumentException(
                    "O minuto do gol deve estar entre 1 e 120."
                );
            }

            // Valida os acréscimos.
            if (dado.getAcrescimos() != null
                    && (dado.getAcrescimos() < 0
                    || dado.getAcrescimos() > 30)) {

                throw new IllegalArgumentException(
                    "Os acréscimos devem estar entre 0 e 30."
                );
            }

            // Verifica o jogador responsável pelo gol.
            if (dado.getJogadorId() == null) {
                throw new IllegalArgumentException(
                    "O jogador responsável pelo gol é obrigatório."
                );
            }

            // Busca o jogador no banco.
            Jogador jogador = jogadorRepository
                    .findById(dado.getJogadorId())
                    .orElseThrow(() ->
                        new IllegalArgumentException(
                            "Jogador não encontrado: "
                            + dado.getJogadorId()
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

            // Verifica se o jogador pertence a um dos times.
            if (!pertenceMandante && !pertenceVisitante) {
                throw new IllegalArgumentException(
                    "O jogador não pertence a nenhum dos times dessa partida."
                );
            }

            // Calcula o placar, considerando gols contra.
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

            // Cria o registro do gol.
            Gol gol = new Gol();

            gol.setMinuto(dado.getMinuto());
            gol.setAcrescimos(dado.getAcrescimos());
            gol.setGolContra(dado.isGolContra());
            gol.setJogador(jogador);
            gol.setPartida(partida);

            golsParaSalvar.add(gol);
        }

        // Define o placar.
        partida.setGolsMandante(golsMandante);
        partida.setGolsVisitante(golsVisitante);

        // Finaliza a partida.
        partida.setStatus("FINALIZADA");

        // Salva os gols.
        if (!golsParaSalvar.isEmpty()) {
            golRepository.saveAll(golsParaSalvar);
        }

        // Salva o resultado.
        partidaRepository.save(partida);

        // Retorna o resultado da partida.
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
