
package com.example.campeonato.service;

import com.example.campeonato.model.Noticia;
import com.example.campeonato.model.Time;
import com.example.campeonato.repository.NoticiaRepository;
import com.example.campeonato.repository.TimeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class NoticiaService {

    private final NoticiaRepository noticiaRepository;
    private final TimeRepository timeRepository;

    public NoticiaService(
            NoticiaRepository noticiaRepository,
            TimeRepository timeRepository) {

        this.noticiaRepository = noticiaRepository;
        this.timeRepository = timeRepository;
    }

    // Lista somente as notícias publicadas.
    @Transactional(readOnly = true)
    public List<Noticia> listarNoticiasPublicadas() {

        return noticiaRepository
                .findByPublicadaTrueOrderByDataPublicacaoDesc();
    }

    // Busca uma notícia pelo ID, desde que esteja publicada.
    @Transactional(readOnly = true)
    public Noticia buscarNoticiaPublicadaPorId(Integer id) {

        return noticiaRepository.findByIdAndPublicadaTrue(id)
                .orElseThrow(() -> new NoSuchElementException(
                    "Notícia não encontrada."
                ));
    }

    // Lista todas as notícias, inclusive rascunhos.
    // Método destinado à administração.
    @Transactional(readOnly = true)
    public List<Noticia> listarTodasParaAdministracao() {

        return noticiaRepository.findAllByOrderByDataPublicacaoDesc();
    }

    // Busca qualquer notícia pelo ID para edição administrativa.
    @Transactional(readOnly = true)
    public Noticia buscarNoticiaParaAdministracao(Integer id) {

        return noticiaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                    "Notícia não encontrada."
                ));
    }

    // Cadastra uma nova notícia.
    @Transactional
    public Noticia criarNoticia(Noticia noticia) {

        validarNoticia(noticia);

        noticia.setId(null);

        noticia.setTimeRelacionado(
            buscarTimeRelacionado(noticia.getTimeRelacionado())
        );

        return noticiaRepository.save(noticia);
    }

    // Atualiza uma notícia existente.
    @Transactional
    public Noticia atualizarNoticia(Integer id, Noticia dados) {

        validarNoticia(dados);

        Noticia noticia = buscarNoticiaParaAdministracao(id);

        noticia.setTitulo(dados.getTitulo().trim());
        noticia.setResumo(dados.getResumo());
        noticia.setConteudo(dados.getConteudo());
        noticia.setImagemUrl(dados.getImagemUrl());
        noticia.setFonteUrl(dados.getFonteUrl());
        noticia.setPublicada(dados.isPublicada());

        noticia.setTimeRelacionado(
            buscarTimeRelacionado(dados.getTimeRelacionado())
        );

        if (dados.getDataPublicacao() != null) {
            noticia.setDataPublicacao(dados.getDataPublicacao());
        }

        return noticiaRepository.save(noticia);
    }

    // Exclui uma notícia.
    @Transactional
    public void excluirNoticia(Integer id) {

        Noticia noticia = buscarNoticiaParaAdministracao(id);

        noticiaRepository.delete(noticia);
    }

    // Verifica se os dados obrigatórios da notícia foram preenchidos.
    private void validarNoticia(Noticia noticia) {

        if (noticia == null) {
            throw new IllegalArgumentException(
                "Os dados da notícia devem ser informados."
            );
        }

        if (noticia.getTitulo() == null
                || noticia.getTitulo().isBlank()) {

            throw new IllegalArgumentException(
                "O título da notícia é obrigatório."
            );
        }

        if (noticia.getTitulo().trim().length() > 180) {
            throw new IllegalArgumentException(
                "O título deve possuir no máximo 180 caracteres."
            );
        }

        if (noticia.getResumo() != null
                && noticia.getResumo().length() > 300) {

            throw new IllegalArgumentException(
                "O resumo deve possuir no máximo 300 caracteres."
            );
        }

        if (noticia.getConteudo() == null
                || noticia.getConteudo().isBlank()) {

            throw new IllegalArgumentException(
                "O conteúdo da notícia é obrigatório."
            );
        }
    }

    // Verifica se o time relacionado realmente existe.
    private Time buscarTimeRelacionado(Time time) {

        if (time == null) {
            return null;
        }

        if (time.getId() == null) {
            throw new IllegalArgumentException(
                "O ID do time relacionado deve ser informado."
            );
        }

        return timeRepository.findById(time.getId())
                .orElseThrow(() -> new NoSuchElementException(
                    "Time relacionado não encontrado."
                ));
    }
}

