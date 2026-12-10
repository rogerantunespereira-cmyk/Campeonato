
package com.example.campeonato.repository;

import com.example.campeonato.model.Noticia;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NoticiaRepository
        extends JpaRepository<Noticia, Integer> {

    // Lista somente notícias publicadas, da mais recente para a mais antiga.
    @EntityGraph(attributePaths = "timeRelacionado")
    List<Noticia> findByPublicadaTrueOrderByDataPublicacaoDesc();

    // Lista todas as notícias, inclusive rascunhos.
    @EntityGraph(attributePaths = "timeRelacionado")
    List<Noticia> findAllByOrderByDataPublicacaoDesc();

    // Busca uma notícia pelo ID somente se estiver publicada.
    @EntityGraph(attributePaths = "timeRelacionado")
    Optional<Noticia> findByIdAndPublicadaTrue(Integer id);

    // Busca notícias publicadas relacionadas a determinado time.
    @EntityGraph(attributePaths = "timeRelacionado")
    List<Noticia> findByTimeRelacionado_IdAndPublicadaTrueOrderByDataPublicacaoDesc(
            Integer timeId
    );
}

