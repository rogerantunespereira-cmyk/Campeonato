package com.example.campeonato.repository;

import com.example.campeonato.model.Gol;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GolRepository extends JpaRepository<Gol, Integer> {

    // Busca os gols válidos para a artilharia
    @Query("""
        SELECT g
        FROM Gol g
        JOIN FETCH g.jogador jogador
        JOIN FETCH jogador.time
        JOIN FETCH g.partida partida
        JOIN FETCH partida.timeMandante
        JOIN FETCH partida.timeVisitante
        WHERE partida.status = 'FINALIZADA'
        AND g.golContra = false
    """)
    List<Gol> buscarGolsParaArtilharia();

    // Isso verifica se uma partida já possui gols registrados
    boolean existsByPartida_Id(Integer partidaId);

    // Isso verifica se um jogador já possui gols registrados
    boolean existsByJogador_Id(Integer jogadorId);

}

