
package com.example.campeonato.dto.request;

import java.time.LocalDateTime;

public class GerarCalendarioRequestDTO {

    private LocalDateTime dataPrimeiraRodada;

    public LocalDateTime getDataPrimeiraRodada() {
        return dataPrimeiraRodada;
    }

    public void setDataPrimeiraRodada(
            LocalDateTime dataPrimeiraRodada) {
        this.dataPrimeiraRodada = dataPrimeiraRodada;
    }
}

