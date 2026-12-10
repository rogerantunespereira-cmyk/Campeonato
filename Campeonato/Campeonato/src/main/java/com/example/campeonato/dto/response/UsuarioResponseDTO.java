
package com.example.campeonato.dto.response;

import java.time.LocalDateTime;

public record UsuarioResponseDTO(
    Integer id,
    String nome,
    String email,
    String perfil,
    LocalDateTime dataCadastro,
    Integer timeFavoritoId,
    String timeFavoritoNome
) {
}

