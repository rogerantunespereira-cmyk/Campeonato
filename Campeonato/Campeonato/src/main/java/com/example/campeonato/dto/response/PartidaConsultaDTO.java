
package com.example.campeonato.dto.response;

import java.time.LocalDateTime;

public record PartidaConsultaDTO(
    Integer id,
    Integer rodada,
    LocalDateTime dataHora,

    Integer idTimeMandante,
    String timeMandante,

    Integer idTimeVisitante,
    String timeVisitante,

    Integer golsMandante,
    Integer golsVisitante,

    String estadio,
    String status
) {
}

