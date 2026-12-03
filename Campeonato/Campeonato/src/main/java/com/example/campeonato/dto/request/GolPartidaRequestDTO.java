package com.example.campeonato.dto.request;

public class GolPartidaRequestDTO {

    private Integer jogadorId;
    private Integer minuto;
    private Integer acrescimos;
    private boolean golContra;

    public GolPartidaRequestDTO() {
    }

    // Os Getters
    public Integer getJogadorId() {
        return jogadorId;
    }

    public Integer getMinuto() {
        return minuto;
    }

    public Integer getAcrescimos() {
        return acrescimos;
    }

    public boolean isGolContra() {
        return golContra;
    }

    // Os Setters
    public void setJogadorId(Integer jogadorId) {
        this.jogadorId = jogadorId;
    }

    public void setMinuto(Integer minuto) {
        this.minuto = minuto;
    }

    public void setAcrescimos(Integer acrescimos) {
        this.acrescimos = acrescimos;
    }

    public void setGolContra(boolean golContra) {
        this.golContra = golContra;
    }
}
