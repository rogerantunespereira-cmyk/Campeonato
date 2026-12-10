package com.example.campeonato.service;

import com.example.campeonato.dto.request.RegistroUsuarioRequestDTO;
import com.example.campeonato.dto.request.LoginRequestDTO;
import com.example.campeonato.dto.response.UsuarioResponseDTO;
import com.example.campeonato.model.Time;
import com.example.campeonato.model.Usuario;
import com.example.campeonato.repository.TimeRepository;
import com.example.campeonato.repository.UsuarioRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AutenticacaoService {

    private final UsuarioRepository usuarioRepository;
    private final TimeRepository timeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AutenticacaoService(
            UsuarioRepository usuarioRepository,
            TimeRepository timeRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository) {

        this.usuarioRepository = usuarioRepository;
        this.timeRepository = timeRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    // Cadastra um novo usuário.
    @Transactional
    public UsuarioResponseDTO registrar(
            RegistroUsuarioRequestDTO dados) {

        validarCadastro(dados);

        String email = dados.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Verifica se o e-mail já está cadastrado.
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {

            throw new IllegalArgumentException(
                "Este e-mail já está cadastrado."
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNome(dados.nome().trim());
        usuario.setEmail(email);

        // A senha é armazenada como hash.
        usuario.setSenhaHash(
            passwordEncoder.encode(dados.senha())
        );

        // Um usuário novo nunca poderá se cadastrar como administrador.
        usuario.setPerfil("USUARIO");

        // O time favorito é opcional.
        if (dados.timeFavoritoId() != null) {

            Time time = timeRepository.findById(
                dados.timeFavoritoId()
            ).orElseThrow(() -> new IllegalArgumentException(
                "O time favorito selecionado não existe."
            ));

            usuario.setTimeDoCoracao(time);
        }

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        return converterParaDTO(usuarioSalvo);
    }

    // Realiza o login do usuário.
    public UsuarioResponseDTO login(
            LoginRequestDTO dados,
            HttpServletRequest request,
            HttpServletResponse response) {

        if (dados == null
                || dados.email() == null
                || dados.email().isBlank()
                || dados.senha() == null
                || dados.senha().isBlank()) {

            throw new IllegalArgumentException(
                "E-mail e senha devem ser informados."
            );
        }

        String email = dados.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        try {

            // Confere o e-mail e a senha.
            Authentication autenticacao =
                    authenticationManager.authenticate(
                        UsernamePasswordAuthenticationToken.unauthenticated(
                            email,
                            dados.senha()
                        )
                    );

            // Cria o contexto de segurança.
            SecurityContext contexto =
                    SecurityContextHolder.createEmptyContext();

            contexto.setAuthentication(autenticacao);

            SecurityContextHolder.setContext(contexto);

            // Salva o contexto na sessão.
            securityContextRepository.saveContext(
                contexto,
                request,
                response
            );

            // Busca os dados atualizados do usuário.
            Usuario usuario = usuarioRepository
                    .findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new IllegalArgumentException(
                        "Usuário não encontrado."
                    ));

            return converterParaDTO(usuario);

        } catch (AuthenticationException e) {

            throw new IllegalArgumentException(
                "E-mail ou senha incorretos."
            );
        }
    }

    // Encerra a sessão do usuário.
    public void logout(
            HttpServletRequest request,
            HttpServletResponse response) {

        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        SecurityContextLogoutHandler logoutHandler =
                new SecurityContextLogoutHandler();

        logoutHandler.logout(
            request,
            response,
            autenticacao
        );
    }

    // Valida os dados recebidos no cadastro.
    private void validarCadastro(
            RegistroUsuarioRequestDTO dados) {

        if (dados == null) {
            throw new IllegalArgumentException(
                "Os dados do cadastro devem ser informados."
            );
        }

        if (dados.nome() == null || dados.nome().isBlank()) {
            throw new IllegalArgumentException(
                "O nome é obrigatório."
            );
        }

        if (dados.nome().trim().length() > 120) {
            throw new IllegalArgumentException(
                "O nome deve possuir no máximo 120 caracteres."
            );
        }

        if (dados.email() == null
                || !dados.email().trim().matches(
                    "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
                )) {

            throw new IllegalArgumentException(
                "Informe um e-mail válido."
            );
        }

        if (dados.senha() == null || dados.senha().length() < 8) {
            throw new IllegalArgumentException(
                "A senha deve possuir pelo menos 8 caracteres."
            );
        }
    }

    // Converte o usuário para um DTO sem expor sua senha.
    private UsuarioResponseDTO converterParaDTO(Usuario usuario) {

        Time timeFavorito = usuario.getTimeDoCoracao();

        return new UsuarioResponseDTO(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getPerfil(),
            usuario.getDataCadastro(),
            timeFavorito != null ? timeFavorito.getId() : null,
            timeFavorito != null ? timeFavorito.getNome() : null
        );
    }
}


