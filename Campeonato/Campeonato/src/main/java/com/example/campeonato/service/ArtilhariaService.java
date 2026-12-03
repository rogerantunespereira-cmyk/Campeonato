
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

@Service
public class ArtilhariaService {

    private final GolRepository golRepository;

    // Construtor
    public ArtilhariaService(GolRepository golRepository) {
        this.golRepository = golRepository;
    }

    // Calcula a artilharia do campeonato
    @Transactional(readOnly = true)
    public List<ArtilheiroDTO> calcularArtilharia() {

        // Busca os gols válidos para a artilharia
        List<Gol> gols = golRepository.buscarGolsParaArtilharia();

        // Armazena as estatísticas de cada jogador
        Map<Integer, EstatisticasArtilheiro> ranking = new HashMap<>();

        // Percorre os gols registrados
        for (Gol gol : gols) {

            Jogador jogador = gol.getJogador();
            Partida partida = gol.getPartida();
            Time time = jogador.getTime();

            // Verifica se o jogador pertence a um dos times da partida
            boolean pertenceAoMandante =
                    time.getId().equals(partida.getTimeMandante().getId());

            boolean pertenceAoVisitante =
                    time.getId().equals(partida.getTimeVisitante().getId());

            if (!pertenceAoMandante && !pertenceAoVisitante) {
                throw new IllegalStateException(
                    "O jogador registrado no gol não pertence a nenhum dos times da partida."
                );
            }

            // Procura o jogador dentro do ranking
            EstatisticasArtilheiro estatisticas =
                    ranking.computeIfAbsent(
                        jogador.getId(),
                        id -> new EstatisticasArtilheiro(jogador, time)
                    );

            // Adiciona um gol ao jogador
            estatisticas.gols++;
        }

        // Transforma o mapa em uma lista
        List<EstatisticasArtilheiro> artilheiros =
                new ArrayList<>(ranking.values());

        // Ordena a tabela pela quantidade de gols e, depois, pelo nome
        artilheiros.sort(
            Comparator.comparingInt(
                (EstatisticasArtilheiro a) -> a.gols
            ).reversed()
            .thenComparing(
                a -> a.jogador.getNome(),
                String.CASE_INSENSITIVE_ORDER
            )
        );

        // Monta a lista de DTOs (Data Transfer Objects) para retornar-los
        List<ArtilheiroDTO> resultado = new ArrayList<>();

        int posicao = 0;
        int golsAnterior = -1;

        for (int i = 0; i < artilheiros.size(); i++) {

            EstatisticasArtilheiro estatisticas = artilheiros.get(i);

            // Os jogadores empatados recebem a mesma posição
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

    // Uma classe auxiliar para armazenar os gols de cada jogador
    private static class EstatisticasArtilheiro {

        private final Jogador jogador;
        private final Time time;

        private int gols = 0;

        public EstatisticasArtilheiro(Jogador jogador, Time time) {
            this.jogador = jogador;
            this.time = time;
        }
    }
}

