package com.example.campeonato.repository;

import com.example.campeonato.model.Partida;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartidaRepository extends JpaRepository<Partida, Integer> {
    
    List<Partida> findByCampeonato_IdOrderByRodadaAsc(
     Integer campeonatoId
    );

    List<Partida> findByCampeonato_IdAndRodadaOrderByDataHoraAsc(
    Integer campeonatoId,
    Integer rodada
    );

    long countByCampeonato_Id(Integer campeonatoId);

    long countByCampeonato_IdAndRodada(
    Integer campeonatoId,
    Integer rodada
    );

    List<Partida> findAllByOrderByRodadaAscDataHoraAsc();

    List<Partida> findByRodadaOrderByDataHoraAsc(Integer rodada);

    List<Partida> findByTimeMandante_IdOrTimeVisitante_IdOrderByRodadaAscDataHoraAsc(
    Integer timeMandanteId,
    Integer timeVisitanteId
    );

}
