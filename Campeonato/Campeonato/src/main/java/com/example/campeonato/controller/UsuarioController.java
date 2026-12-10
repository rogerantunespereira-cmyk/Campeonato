
package com.example.campeonato.controller;

import com.example.campeonato.dto.request.PerfilRequestDTO;
import com.example.campeonato.dto.request.TimeFavoritoDTO;
import com.example.campeonato.dto.response.UsuarioResponseDTO;
import com.example.campeonato.service.UsuarioService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Consulta o perfil do usuário autenticado.
    @GetMapping("/me")
    public ResponseEntity<?> meuPerfil(Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Usuário não autenticado."));
        }

        UsuarioResponseDTO usuario =
                usuarioService.buscarPerfilPorEmail(principal.getName());

        return ResponseEntity.ok(usuario);
    }

    // Atualiza os dados do próprio perfil.
    @PutMapping("/me")
    public ResponseEntity<?> atualizarPerfil(
            Principal principal,
            @RequestBody PerfilRequestDTO dados) {

        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Usuário não autenticado."));
        }

        UsuarioResponseDTO usuario =
                usuarioService.atualizarPerfil(
                    principal.getName(),
                    dados
                );

        return ResponseEntity.ok(usuario);
    }

    // Atualiza o time favorito do usuário.
    @PatchMapping("/me/time-favorito")
    public ResponseEntity<?> atualizarTimeFavorito(
            Principal principal,
            @RequestBody TimeFavoritoDTO dados) {

        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Usuário não autenticado."));
        }

        UsuarioResponseDTO usuario =
                usuarioService.atualizarTimeFavorito(
                    principal.getName(),
                    dados.timeId()
                );

        return ResponseEntity.ok(usuario);
    }
}

