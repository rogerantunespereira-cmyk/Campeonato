
package com.example.campeonato.controller;

import com.example.campeonato.dto.request.RegistroUsuarioRequestDTO;
import com.example.campeonato.dto.request.LoginRequestDTO;
import com.example.campeonato.dto.response.UsuarioResponseDTO;
import com.example.campeonato.service.AutenticacaoService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.web.csrf.CsrfToken;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AutenticacaoController {

    private final AutenticacaoService autenticacaoService;

    public AutenticacaoController(
            AutenticacaoService autenticacaoService) {

        this.autenticacaoService = autenticacaoService;
    }

    // Realiza o cadastro de um novo usuário.
    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(
            @RequestBody RegistroUsuarioRequestDTO dados) {

        try {

            UsuarioResponseDTO usuario =
                    autenticacaoService.registrar(dados);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(usuario);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    // Realiza o login do usuário.
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequestDTO dados,
            HttpServletRequest request,
            HttpServletResponse response) {

        try {

            UsuarioResponseDTO usuario =
                    autenticacaoService.login(
                        dados,
                        request,
                        response
                    );

            return ResponseEntity.ok(usuario);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "E-mail ou senha incorretos."));
        }
    }

    // Encerra a sessão do usuário.
    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            HttpServletRequest request,
            HttpServletResponse response) {

        autenticacaoService.logout(request, response);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/csrf")
    public Map<String, String> obterTokenCsrf(CsrfToken csrfToken) {

        return Map.of("token", csrfToken.getToken());
    }
}

