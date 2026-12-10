
package com.example.campeonato.service;

import com.example.campeonato.dto.response.ArtilheiroDTO;

import com.example.campeonato.model.Gol;
import com.example.campeonato.model.Jogador;
import com.example.campeonato.model.Partida;
import com.example.campeonato.model.Time;

import com.example.campeonato.repository.GolRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ArtilhariaService {

    private final GolRepository golRepository;

    public ArtilhariaService(GolRepository golRepository) {
        this.golRepository = golRepository;
    }

    // Calcula a artilharia do campeonato.
    @Transactional(readOnly = true)
    public List<ArtilheiroDTO> calcularArtilharia() {

        // Busca os gols válidos para a artilharia.
        List<Gol> gols =
                golRepository.buscarGolsParaArtilharia();

        // Armazena as estatísticas dos jogadores.
        Map<Integer, EstatisticasArtilheiro> ranking =
                new HashMap<>();

        // Percorre os gols encontrados.
        for (Gol gol : gols) {

            if (gol == null) {
                throw new IllegalStateException(
                    "Foi encontrado um registro de gol inválido."
                );
            }

            Jogador jogador = gol.getJogador();
            Partida partida = gol.getPartida();

            if (jogador == null || partida == null) {
                throw new IllegalStateException(
                    "Um gol possui jogador ou partida não identificados."
                );
            }

            // Confere se a partida foi finalizada.
            if (!"FINALIZADA".equalsIgnoreCase(partida.getStatus())) {
                continue;
            }

            // Gols contra não entram na artilharia.
            if (gol.isGolContra()) {
                continue;
            }

            Time time = jogador.getTime();

            if (time == null) {
                throw new IllegalStateException(
                    "O jogador registrado no gol não possui time."
                );
            }

            Time mandante = partida.getTimeMandante();
            Time visitante = partida.getTimeVisitante();

            if (mandante == null || visitante == null) {
                throw new IllegalStateException(
                    "A partida possui equipes não identificadas."
                );
            }

            // Verifica se o jogador pertence a um dos participantes.
            boolean pertenceAoMandante =
                    Objects.equals(
                        time.getId(),
                        mandante.getId()
                    );

            boolean pertenceAoVisitante =
                    Objects.equals(
                        time.getId(),
                        visitante.getId()
                    );

            if (!pertenceAoMandante && !pertenceAoVisitante) {
                throw new IllegalStateException(
                    "O jogador registrado no gol não pertence a nenhum dos times da partida."
                );
            }

            // Procura o jogador no ranking.
            EstatisticasArtilheiro estatisticas =
                    ranking.computeIfAbsent(
                        jogador.getId(),
                        id -> new EstatisticasArtilheiro(
                            jogador,
                            time
                        )
                    );

            // Adiciona um gol ao jogador.
            estatisticas.gols++;
        }

        // Transforma o mapa em uma lista.
        List<EstatisticasArtilheiro> artilheiros =
                new ArrayList<>(ranking.values());

        // Ordena por gols e depois por nome.
        artilheiros.sort(
            Comparator.comparingInt(
                (EstatisticasArtilheiro a) -> a.gols
            ).reversed()

            .thenComparing(
                a -> a.jogador.getNome(),
                String.CASE_INSENSITIVE_ORDER
            )
        );

        // Monta a lista de DTOs.
        List<ArtilheiroDTO> resultado = new ArrayList<>();

        int posicao = 0;
        int golsAnterior = -1;

        for (int i = 0; i < artilheiros.size(); i++) {

            EstatisticasArtilheiro estatisticas =
                    artilheiros.get(i);

            // Jogadores empatados recebem a mesma posição.
            if (estatisticas.gols != golsAnterior) {
                posicao = i + 1;
            }

            ArtilheiroDTO dto = new ArtilheiroDTO(
                posicao,
                estatisticas.jogador.getId(),
                estatisticas.jogador.getNome(),
                estatisticas.time.getId(),
                estatisticas.time.getNome(),
                estatisticas.time.getSigla(),
                estatisticas.gols
            );

            resultado.add(dto);

            golsAnterior = estatisticas.gols;
        }

        return resultado;
    }

    // Armazena os gols de cada jogador.
    private static class EstatisticasArtilheiro {

        private final Jogador jogador;
        private final Time time;

        private int gols = 0;

        public EstatisticasArtilheiro(
                Jogador jogador,
                Time time) {

            this.jogador = jogador;
            this.time = time;
        }
    }
}
