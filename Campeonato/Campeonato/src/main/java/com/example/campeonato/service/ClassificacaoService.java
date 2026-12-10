
package com.example.campeonato.service;

import com.example.campeonato.dto.response.ClassificacaoDTO;

import com.example.campeonato.model.Campeonato;
import com.example.campeonato.model.Partida;
import com.example.campeonato.model.Time;

import com.example.campeonato.repository.CampeonatoRepository;
import com.example.campeonato.repository.PartidaRepository;
import com.example.campeonato.repository.TimeRepository;

import com.example.campeonato.config.RegrasCampeonato;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ClassificacaoService {

    private final CampeonatoRepository campeonatoRepository;
    private final TimeRepository timeRepository;
    private final PartidaRepository partidaRepository;

    public ClassificacaoService(
            CampeonatoRepository campeonatoRepository,
            TimeRepository timeRepository,
            PartidaRepository partidaRepository) {

        this.campeonatoRepository = campeonatoRepository;
        this.timeRepository = timeRepository;
        this.partidaRepository = partidaRepository;
    }

    // Calcula a classificação do campeonato.
    @Transactional(readOnly = true)
    public List<ClassificacaoDTO> calcularClassificacao() {

        // Busca o campeonato cadastrado.
        List<Campeonato> campeonatos =
                campeonatoRepository.findAll();

        if (campeonatos.size() != 1) {
            throw new IllegalStateException(
                "O sistema precisa possuir exatamente um campeonato cadastrado."
            );
        }

        Campeonato campeonato = campeonatos.get(0);

        // Busca somente os cinco times desse campeonato.
        List<Time> times =
                timeRepository.findByCampeonato_IdOrderByNomeAsc(
                    campeonato.getId()
                );

        // Confere a quantidade de equipes.
        if (times.size() != RegrasCampeonato.QUANTIDADE_TIMES) {
            throw new IllegalStateException(
                "O campeonato precisa possuir exatamente cinco equipes."
            );
        }

        // Busca somente as partidas do campeonato.
        List<Partida> partidas =
                partidaRepository.findByCampeonato_IdOrderByRodadaAsc(
                    campeonato.getId()
                );

        // Cria um mapa com as estatísticas de cada equipe.
        Map<Integer, EstatisticasTime> tabela = new HashMap<>();

        for (Time time : times) {
            tabela.put(time.getId(), new EstatisticasTime(time));
        }

        // Analisa somente as partidas finalizadas.
        for (Partida partida : partidas) {

            if (!"FINALIZADA".equalsIgnoreCase(partida.getStatus())) {
                continue;
            }

            Integer golsMandante = partida.getGolsMandante();
            Integer golsVisitante = partida.getGolsVisitante();

            if (golsMandante == null || golsVisitante == null) {
                throw new IllegalStateException(
                    "Partida finalizada sem resultado registrado."
                );
            }

            Time mandante = partida.getTimeMandante();
            Time visitante = partida.getTimeVisitante();

            if (mandante == null || visitante == null) {
                throw new IllegalStateException(
                    "Uma partida possui equipes não identificadas."
                );
            }

            // Verifica se as equipes são diferentes.
            if (mandante.getId().equals(visitante.getId())) {
                throw new IllegalStateException(
                    "Uma partida não pode ter o mesmo time como mandante e visitante."
                );
            }

            // Busca as estatísticas de cada equipe.
            EstatisticasTime estatMandante =
                    tabela.get(mandante.getId());

            EstatisticasTime estatVisitante =
                    tabela.get(visitante.getId());

            if (estatMandante == null || estatVisitante == null) {
                throw new IllegalStateException(
                    "Um dos times da partida não pertence ao campeonato."
                );
            }

            // Atualiza os jogos realizados.
            estatMandante.jogos++;
            estatVisitante.jogos++;

            // Atualiza gols marcados e sofridos.
            estatMandante.golsPro += golsMandante;
            estatMandante.golsContra += golsVisitante;

            estatVisitante.golsPro += golsVisitante;
            estatVisitante.golsContra += golsMandante;

            // Verifica o resultado da partida.
            if (golsMandante > golsVisitante) {

                estatMandante.vitorias++;
                estatMandante.pontos += 3;

                estatVisitante.derrotas++;

            } else if (golsVisitante > golsMandante) {

                estatVisitante.vitorias++;
                estatVisitante.pontos += 3;

                estatMandante.derrotas++;

            } else {

                estatMandante.empates++;
                estatVisitante.empates++;

                estatMandante.pontos++;
                estatVisitante.pontos++;
            }
        }

        // Transforma as estatísticas em uma lista.
        List<EstatisticasTime> classificacao =
                new ArrayList<>(tabela.values());

        // Ordena conforme os critérios de classificação.
        classificacao.sort(
            Comparator.comparingInt(
                (EstatisticasTime e) -> e.pontos
            ).reversed()

            .thenComparing(
                Comparator.comparingInt(
                    (EstatisticasTime e) -> e.vitorias
                ).reversed()
            )

            .thenComparing(
                Comparator.comparingInt(
                    (EstatisticasTime e) ->
                        e.golsPro - e.golsContra
                ).reversed()
            )

            .thenComparing(
                Comparator.comparingInt(
                    (EstatisticasTime e) -> e.golsPro
                ).reversed()
            )

            .thenComparing(
                e -> e.time.getNome(),
                Comparator.nullsLast(
                    String.CASE_INSENSITIVE_ORDER
                )
            )
        );

        // Converte as estatísticas em DTOs.
        List<ClassificacaoDTO> resultado = new ArrayList<>();

        for (int i = 0; i < classificacao.size(); i++) {

            EstatisticasTime estat = classificacao.get(i);

            Integer saldoGols =
                    estat.golsPro - estat.golsContra;

            ClassificacaoDTO dto = new ClassificacaoDTO(
                i + 1,
                estat.time.getId(),
                estat.time.getNome(),
                estat.time.getSigla(),
                estat.pontos,
                estat.jogos,
                estat.vitorias,
                estat.empates,
                estat.derrotas,
                estat.golsPro,
                estat.golsContra,
                saldoGols
            );

            resultado.add(dto);
        }

        return resultado;
    }

    // Armazena as estatísticas de cada equipe.
    private static class EstatisticasTime {

        private final Time time;

        private int pontos = 0;
        private int jogos = 0;
        private int vitorias = 0;
        private int empates = 0;
        private int derrotas = 0;

        private int golsPro = 0;
        private int golsContra = 0;

        public EstatisticasTime(Time time) {
            this.time = time;
        }
    }
}
