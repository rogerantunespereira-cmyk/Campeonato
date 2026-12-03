package com.example.campeonato.dto.request;

import java.util.List;

public class FinalizarPartidaDTO {

    private List<GolPartidaRequestDTO> gols;

    public FinalizarPartidaDTO() {
    }

    public List<GolPartidaRequestDTO> getGols() {
        return gols;
    }

    public void setGols(List<GolPartidaRequestDTO> gols) {
        this.gols = gols;
    }
}

