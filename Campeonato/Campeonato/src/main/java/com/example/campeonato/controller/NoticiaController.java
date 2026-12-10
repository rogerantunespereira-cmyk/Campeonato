
package com.example.campeonato.controller;

import com.example.campeonato.model.Noticia;
import com.example.campeonato.service.NoticiaService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/noticias")
public class NoticiaController {

    private final NoticiaService noticiaService;

    public NoticiaController(NoticiaService noticiaService) {
        this.noticiaService = noticiaService;
    }

    // Lista somente as notícias publicadas.
    @GetMapping
    public List<Noticia> listarNoticias() {

        return noticiaService.listarNoticiasPublicadas();
    }

    // Busca uma notícia publicada pelo ID.
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarNoticia(@PathVariable Integer id) {

        try {

            return ResponseEntity.ok(
                noticiaService.buscarNoticiaPublicadaPorId(id)
            );

        } catch (NoSuchElementException e) {

            return ResponseEntity.notFound().build();
        }
    }

    // Lista todas as notícias, inclusive rascunhos.
    // Rota destinada à administração.
    @GetMapping("/administracao")
    public List<Noticia> listarTodasAdministracao() {

        return noticiaService.listarTodasParaAdministracao();
    }

    // Busca uma notícia para edição administrativa.
    @GetMapping("/administracao/{id}")
    public ResponseEntity<?> buscarAdministracao(
            @PathVariable Integer id) {

        try {

            return ResponseEntity.ok(
                noticiaService.buscarNoticiaParaAdministracao(id)
            );

        } catch (NoSuchElementException e) {

            return ResponseEntity.notFound().build();
        }
    }

    // Cadastra uma nova notícia.
    @PostMapping
    public ResponseEntity<?> criarNoticia(
            @RequestBody Noticia noticia) {

        try {

            Noticia noticiaSalva =
                    noticiaService.criarNoticia(noticia);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(noticiaSalva);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // Atualiza uma notícia existente.
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarNoticia(
            @PathVariable Integer id,
            @RequestBody Noticia noticia) {

        try {

            Noticia noticiaAtualizada =
                    noticiaService.atualizarNoticia(id, noticia);

            return ResponseEntity.ok(noticiaAtualizada);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // Exclui uma notícia.
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluirNoticia(
            @PathVariable Integer id) {

        try {

            noticiaService.excluirNoticia(id);

            return ResponseEntity.noContent().build();

        } catch (NoSuchElementException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }
}
