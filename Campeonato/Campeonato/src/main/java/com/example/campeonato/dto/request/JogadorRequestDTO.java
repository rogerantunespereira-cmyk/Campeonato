
package com.example.campeonato.dto.request;

import java.time.LocalDate;

public record JogadorRequestDTO(
    String nome,
    LocalDate dataNascimento,
    String posicao,
    Integer numeroCamisa,
    Integer timeId
) {
}

