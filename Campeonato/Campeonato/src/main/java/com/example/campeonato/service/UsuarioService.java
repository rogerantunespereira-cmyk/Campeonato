
package com.example.campeonato.service;

import com.example.campeonato.dto.request.PerfilRequestDTO;
import com.example.campeonato.dto.response.UsuarioResponseDTO;
import com.example.campeonato.model.Time;
import com.example.campeonato.model.Usuario;
import com.example.campeonato.repository.TimeRepository;
import com.example.campeonato.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final TimeRepository timeRepository;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            TimeRepository timeRepository) {

        this.usuarioRepository = usuarioRepository;
        this.timeRepository = timeRepository;
    }

    // Busca o perfil do usuário utilizando seu e-mail.
    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPerfilPorEmail(String email) {

        Usuario usuario = buscarUsuario(email);

        return converterParaDTO(usuario);
    }

    // Atualiza o nome do usuário.
    @Transactional
    public UsuarioResponseDTO atualizarPerfil(
            String email,
            PerfilRequestDTO dados) {

        if (dados == null
                || dados.nome() == null
                || dados.nome().isBlank()) {

            throw new IllegalArgumentException(
                "O nome do usuário deve ser informado."
            );
        }

        Usuario usuario = buscarUsuario(email);

        usuario.setNome(dados.nome().trim());

        Usuario usuarioAtualizado = usuarioRepository.save(usuario);

        return converterParaDTO(usuarioAtualizado);
    }

    // Atualiza ou remove o time favorito do usuário.
    @Transactional
    public UsuarioResponseDTO atualizarTimeFavorito(
            String email,
            Integer timeId) {

        Usuario usuario = buscarUsuario(email);

        if (timeId == null) {

            usuario.setTimeDoCoracao(null);

        } else {

            Time time = timeRepository.findById(timeId)
                    .orElseThrow(() -> new IllegalArgumentException(
                        "O time selecionado não existe."
                    ));

            usuario.setTimeDoCoracao(time);
        }

        Usuario usuarioAtualizado = usuarioRepository.save(usuario);

        return converterParaDTO(usuarioAtualizado);
    }

    // Localiza um usuário pelo e-mail.
    private Usuario buscarUsuario(String email) {

        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Usuário não encontrado."
                ));
    }

    // Converte a entidade Usuario para UsuarioResponseDTO.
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

