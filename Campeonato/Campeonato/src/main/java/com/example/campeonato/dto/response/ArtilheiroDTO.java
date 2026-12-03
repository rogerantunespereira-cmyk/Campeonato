package com.example.campeonato.dto.response;

public class ArtilheiroDTO {

    private Integer posicao;

    private Integer idJogador;
    private String nomeJogador;

    private Integer idTime;
    private String nomeTime;
    private String siglaTime;

    private Integer gols;

    // O Construtor
    public ArtilheiroDTO(
            Integer posicao,
            Integer idJogador,
            String nomeJogador,
            Integer idTime,
            String nomeTime,
            String siglaTime,
            Integer gols) {

        this.posicao = posicao;

        this.idJogador = idJogador;
        this.nomeJogador = nomeJogador;

        this.idTime = idTime;
        this.nomeTime = nomeTime;
        this.siglaTime = siglaTime;

        this.gols = gols;
    }

    // Os Getters
    public Integer getPosicao() {
        return posicao;
    }

    public Integer getIdJogador() {
        return idJogador;
    }

    public String getNomeJogador() {
        return nomeJogador;
    }

    public Integer getIdTime() {
        return idTime;
    }

    public String getNomeTime() {
        return nomeTime;
    }

    public String getSiglaTime() {
        return siglaTime;
    }

    public Integer getGols() {
        return gols;
    }
}
