package com.example.campeonato.service;

import com.example.campeonato.dto.response.ClassificacaoDTO;
import com.example.campeonato.model.Partida;
import com.example.campeonato.model.Time;
import com.example.campeonato.repository.PartidaRepository;
import com.example.campeonato.repository.TimeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ClassificacaoService {

    private final TimeRepository timeRepository;
    private final PartidaRepository partidaRepository;

    // Construtor
    public ClassificacaoService(
            TimeRepository timeRepository,
            PartidaRepository partidaRepository) {

        this.timeRepository = timeRepository;
        this.partidaRepository = partidaRepository;
    }

    // Calcula a classificação do campeonato
    @Transactional(readOnly = true)
    public List<ClassificacaoDTO> calcularClassificacao() {

        // Busca todos os times cadastrados
        List<Time> times = timeRepository.findAll();

        // Busca todas as partidas cadastradas
        List<Partida> partidas = partidaRepository.findAll();

        // Cria um mapa com as estatísticas de cada time
        Map<Integer, EstatisticasTime> tabela = new HashMap<>();

        for (Time time : times) {
            tabela.put(time.getId(), new EstatisticasTime(time));
        }

        // Analisa somente as partidas que foram finalizadas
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

            if (mandante.getId().equals(visitante.getId())) {
                throw new IllegalStateException(
                    "Uma partida não pode ter o mesmo time como mandante e visitante."
                );
            }

            EstatisticasTime estatMandante = tabela.get(mandante.getId());
            EstatisticasTime estatVisitante = tabela.get(visitante.getId());

            if (estatMandante == null || estatVisitante == null) {
                throw new IllegalStateException(
                    "Um dos times da partida não está cadastrado no campeonato."
                );
            }

            // Atualiza os jogos realizados
            estatMandante.jogos++;
            estatVisitante.jogos++;

            // Atualiza os gols marcados e sofridos
            estatMandante.golsPro += golsMandante;
            estatMandante.golsContra += golsVisitante;

            estatVisitante.golsPro += golsVisitante;
            estatVisitante.golsContra += golsMandante;

            // Verifica o resultado da partida
            if (golsMandante > golsVisitante) {

                // Vitória do time mandante
                estatMandante.vitorias++;
                estatMandante.pontos += 3;

                // Derrota do timevisitante
                estatVisitante.derrotas++;

            } else if (golsVisitante > golsMandante) {

                // Vitória do time visitante
                estatVisitante.vitorias++;
                estatVisitante.pontos += 3;

                // Derrota do time mandante
                estatMandante.derrotas++;

            } else {

                // Empate
                estatMandante.empates++;
                estatVisitante.empates++;

                estatMandante.pontos++;
                estatVisitante.pontos++;
            }
        }

        // Transforma os valores do mapa em uma lista (ArrayList) para poder ordenar
        List<EstatisticasTime> classificacao =
                new ArrayList<>(tabela.values());

        // Ordena os times pelos critérios de classificação do campeonato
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
                    (EstatisticasTime e) -> e.golsPro - e.golsContra
                ).reversed()
            )

            .thenComparing(
                Comparator.comparingInt(
                    (EstatisticasTime e) -> e.golsPro
                ).reversed()
            )

            .thenComparing(
                e -> e.time.getNome(),
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
            )
        );

        // Isso converte as estatísticas para DTOs ( Data Transfer Objects = Objetos de Transferência de Dados )
        List<ClassificacaoDTO> resultado = new ArrayList<>();

        for (int i = 0; i < classificacao.size(); i++) {

            EstatisticasTime estat = classificacao.get(i);

            Integer saldoGols = estat.golsPro - estat.golsContra;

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

    // Uma Classe auxiliar para guardar as estatísticas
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
