
package com.example.campeonato.repository;

import com.example.campeonato.model.Time;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimeRepository extends JpaRepository<Time, Integer> {

    // Isso pesquisa times pelo seu nome ou pela sua sigla
    List<Time> findTop10ByNomeContainingIgnoreCaseOrSiglaContainingIgnoreCaseOrderByNomeAsc(
            String nome,
            String sigla
    );

    List<Time> findByCampeonato_IdOrderByNomeAsc(
    Integer campeonatoId
    );

    long countByCampeonato_Id(Integer campeonatoId);

   

}
