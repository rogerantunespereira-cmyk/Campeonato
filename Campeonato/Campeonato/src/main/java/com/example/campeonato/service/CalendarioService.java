package com.example.campeonato.service;

import com.example.campeonato.config.RegrasCampeonato;
import com.example.campeonato.model.Campeonato;
import com.example.campeonato.model.Partida;
import com.example.campeonato.model.Time;
import com.example.campeonato.repository.CampeonatoRepository;
import com.example.campeonato.repository.PartidaRepository;
import com.example.campeonato.repository.TimeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class CalendarioService {

    private final CampeonatoRepository campeonatoRepository;
    private final TimeRepository timeRepository;
    private final PartidaRepository partidaRepository;

    public CalendarioService(
            CampeonatoRepository campeonatoRepository,
            TimeRepository timeRepository,
            PartidaRepository partidaRepository) {

        this.campeonatoRepository = campeonatoRepository;
        this.timeRepository = timeRepository;
        this.partidaRepository = partidaRepository;
    }

    @Transactional
    public List<Partida> gerarCalendario(
            Integer campeonatoId,
            LocalDateTime dataPrimeiraRodada) {

        if (dataPrimeiraRodada == null) {
            throw new IllegalArgumentException(
                "A data da primeira rodada deve ser informada."
            );
        }

        // Busca o campeonato cadastrado.
        Campeonato campeonato = campeonatoRepository.findById(campeonatoId)
                .orElseThrow(() -> new NoSuchElementException(
                    "Campeonato não encontrado."
                ));

        // Busca as equipes pertencentes ao campeonato.
        List<Time> times = timeRepository
                .findByCampeonato_IdOrderByNomeAsc(campeonatoId);

        // Verifica se existem exatamente cinco equipes.
        if (times.size() != RegrasCampeonato.QUANTIDADE_TIMES) {
            throw new IllegalStateException(
                "O campeonato precisa possuir exatamente cinco equipes."
            );
        }

        // Impede que o calendário seja cadastrado novamente.
        if (partidaRepository.countByCampeonato_Id(campeonatoId) > 0) {
            throw new IllegalStateException(
                "Já existem partidas cadastradas neste campeonato."
            );
        }

        // Organiza as equipes utilizando suas siglas.
        Map<String, Time> timesPorSigla = new HashMap<>();

        for (Time time : times) {

            if (time.getSigla() == null || time.getSigla().isBlank()) {
                throw new IllegalStateException(
                    "Todas as equipes precisam possuir uma sigla."
                );
            }

            String sigla = time.getSigla()
                    .trim()
                    .toUpperCase(Locale.ROOT);

            if (timesPorSigla.putIfAbsent(sigla, time) != null) {
                throw new IllegalStateException(
                    "Existem equipes com siglas repetidas."
                );
            }

            if (time.getEstadio() == null) {
                throw new IllegalStateException(
                    "A equipe " + time.getNome()
                    + " ainda não possui estádio cadastrado."
                );
            }
        }

        // Confere se as cinco equipes são as participantes esperadas.
        Set<String> siglasEsperadas = Set.of(
            "FLA", "COR", "PAL", "JEC", "CRU"
        );

        if (!timesPorSigla.keySet().equals(siglasEsperadas)) {
            throw new IllegalStateException(
                "As equipes cadastradas não correspondem aos cinco participantes."
            );
        }

        // Define os confrontos das dez rodadas.
        List<Confronto> confrontos = List.of(

            // PRIMEIRO TURNO

            new Confronto(1, "COR", "CRU"),
            new Confronto(1, "PAL", "JEC"),

            new Confronto(2, "FLA", "CRU"),
            new Confronto(2, "COR", "PAL"),

            new Confronto(3, "FLA", "JEC"),
            new Confronto(3, "CRU", "PAL"),

            new Confronto(4, "FLA", "PAL"),
            new Confronto(4, "JEC", "COR"),

            new Confronto(5, "FLA", "COR"),
            new Confronto(5, "JEC", "CRU"),

            // SEGUNDO TURNO

            new Confronto(6, "CRU", "COR"),
            new Confronto(6, "JEC", "PAL"),

            new Confronto(7, "CRU", "FLA"),
            new Confronto(7, "PAL", "COR"),

            new Confronto(8, "JEC", "FLA"),
            new Confronto(8, "PAL", "CRU"),

            new Confronto(9, "PAL", "FLA"),
            new Confronto(9, "COR", "JEC"),

            new Confronto(10, "COR", "FLA"),
            new Confronto(10, "CRU", "JEC")
        );

        // Verifica se o calendário respeita todas as regras do campeonato.
        validarConfrontos(confrontos);

        List<Partida> partidas = new ArrayList<>();

        // Transforma cada confronto em uma partida do banco.
        for (Confronto confronto : confrontos) {

            Time mandante = timesPorSigla.get(confronto.mandante());
            Time visitante = timesPorSigla.get(confronto.visitante());

            Partida partida = new Partida();

            partida.setCampeonato(campeonato);
            partida.setRodada(confronto.rodada());

            partida.setTimeMandante(mandante);
            partida.setTimeVisitante(visitante);

            // Utiliza o estádio do mandante.
            partida.setEstadio(mandante.getEstadio());

            // Cada rodada acontece uma semana depois da anterior.
            partida.setDataHora(
                dataPrimeiraRodada.plusWeeks(confronto.rodada() - 1)
            );

            partida.setStatus("AGENDADA");

            partidas.add(partida);
        }

        // Salva as vinte partidas no banco de dados.
        return partidaRepository.saveAll(partidas);
    }

    private void validarConfrontos(List<Confronto> confrontos) {

        if (confrontos.size() != RegrasCampeonato.TOTAL_PARTIDAS) {
            throw new IllegalStateException(
                "O calendário precisa possuir vinte partidas."
            );
        }

        Map<String, Integer> jogosPorTime = new HashMap<>();
        Map<String, Integer> mandosPorTime = new HashMap<>();
        Map<String, Integer> visitasPorTime = new HashMap<>();
        Map<Integer, Integer> jogosPorRodada = new HashMap<>();
        Map<String, Integer> confrontosPorDupla = new HashMap<>();

        Set<String> mandosRegistrados = new HashSet<>();
        Set<String> equipesNaRodada = new HashSet<>();

        for (Confronto confronto : confrontos) {

            String mandante = confronto.mandante();
            String visitante = confronto.visitante();

            if (mandante.equals(visitante)) {
                throw new IllegalStateException(
                    "Uma equipe não pode enfrentar a si mesma."
                );
            }

            if (confronto.rodada() < 1
                    || confronto.rodada() > RegrasCampeonato.QUANTIDADE_RODADAS) {
                throw new IllegalStateException(
                    "Existe uma partida em uma rodada inválida."
                );
            }

            // Impede que uma equipe dispute duas partidas na mesma rodada.
            String chaveMandante = confronto.rodada() + "|" + mandante;
            String chaveVisitante = confronto.rodada() + "|" + visitante;

           if (!equipesNaRodada.add(chaveMandante)
           || !equipesNaRodada.add(chaveVisitante)) {

                throw new IllegalStateException(
                    "Uma equipe não pode disputar duas partidas na mesma rodada."
                );
            }

            jogosPorTime.merge(mandante, 1, Integer::sum);
            jogosPorTime.merge(visitante, 1, Integer::sum);

            mandosPorTime.merge(mandante, 1, Integer::sum);
            visitasPorTime.merge(visitante, 1, Integer::sum);

            jogosPorRodada.merge(confronto.rodada(), 1, Integer::sum);

            String dupla = mandante.compareTo(visitante) < 0
                    ? mandante + "|" + visitante
                    : visitante + "|" + mandante;

            confrontosPorDupla.merge(dupla, 1, Integer::sum);

            mandosRegistrados.add(mandante + ">" + visitante);
        }

        // Cada rodada deve possuir exatamente duas partidas.
        for (int rodada = 1;
                rodada <= RegrasCampeonato.QUANTIDADE_RODADAS;
                rodada++) {

            if (jogosPorRodada.getOrDefault(rodada, 0)
                    != RegrasCampeonato.PARTIDAS_POR_RODADA) {

                throw new IllegalStateException(
                    "A rodada " + rodada + " não possui duas partidas."
                );
            }
        }

        // Cada equipe precisa jogar oito vezes:
        // quatro como mandante e quatro como visitante do estádio.
        for (String sigla : List.of("FLA", "COR", "PAL", "JEC", "CRU")) {

            if (jogosPorTime.getOrDefault(sigla, 0)
                    != RegrasCampeonato.PARTIDAS_POR_TIME) {

                throw new IllegalStateException(
                    "A equipe " + sigla + " não possui oito partidas."
                );
            }

            if (mandosPorTime.getOrDefault(sigla, 0) != 4
                    || visitasPorTime.getOrDefault(sigla, 0) != 4) {

                throw new IllegalStateException(
                    "A equipe " + sigla
                    + " precisa ter quatro partidas em casa e quatro fora."
                );
            }
        }

        // Existem dez duplas de equipes.
        if (confrontosPorDupla.size() != 10) {
            throw new IllegalStateException(
                "O calendário possui confrontos incorretos."
            );
        }

        // Cada dupla precisa se enfrentar no máximo duas vezes,
        // com inversão de mando de campo, ou seja, não no mesmo estádio.
        for (Map.Entry<String, Integer> entrada
                : confrontosPorDupla.entrySet()) {

            if (entrada.getValue() != 2) {
                throw new IllegalStateException(
                    "Uma dupla de equipes não se enfrenta exatamente duas vezes."
                );
            }

            String[] dupla = entrada.getKey().split("\\|");

            String confrontoIda = dupla[0] + ">" + dupla[1];
            String confrontoVolta = dupla[1] + ">" + dupla[0];

            if (!mandosRegistrados.contains(confrontoIda)
                    || !mandosRegistrados.contains(confrontoVolta)) {

                throw new IllegalStateException(
                    "Um confronto não possui os mandos de campo invertidos."
                );
            }
        }
    }

    // É tipo um confronto antes de virar uma partida.
    private record Confronto(
        int rodada,
        String mandante,
        String visitante
    ) {
    }
}

