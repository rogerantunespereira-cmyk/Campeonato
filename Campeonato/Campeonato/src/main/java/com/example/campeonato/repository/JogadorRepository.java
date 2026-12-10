
package com.example.campeonato.repository;

import com.example.campeonato.model.Jogador;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface JogadorRepository extends JpaRepository<Jogador, Integer> {

    // Isso pesquisa jogadores pelo nome e carrega seu time
    @EntityGraph(attributePaths = "time")
    List<Jogador> findTop10ByNomeContainingIgnoreCaseOrderByNomeAsc(
            String nome
    );

    @EntityGraph(attributePaths = "time")
    List<Jogador> findAllByOrderByNomeAsc();

    @EntityGraph(attributePaths = "time")
    List<Jogador> findByTime_IdOrderByNomeAsc(Integer timeId);


    @EntityGraph(attributePaths = "time")
    List<Jogador> findTop10ByTime_Campeonato_IdAndNomeContainingIgnoreCaseOrderByNomeAsc(
    Integer campeonatoId,
    String nome
);


}

