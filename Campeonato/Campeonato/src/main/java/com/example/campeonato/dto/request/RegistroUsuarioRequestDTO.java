
package com.example.campeonato.dto.request;

public record RegistroUsuarioRequestDTO(
    String nome,
    String email,
    String senha,
    Integer timeFavoritoId
) {
}
