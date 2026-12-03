package com.example.campeonato.dto.response;

public class ClassificacaoDTO {

    private Integer posicao;
    private Integer idTime;
    private String nomeTime;
    private String sigla;

    private Integer pontos;
    private Integer jogos;
    private Integer vitorias;
    private Integer empates;
    private Integer derrotas;

    private Integer golsPro;
    private Integer golsContra;
    private Integer saldoGols;

    // O Construtor
    public ClassificacaoDTO(
            Integer posicao,
            Integer idTime,
            String nomeTime,
            String sigla,
            Integer pontos,
            Integer jogos,
            Integer vitorias,
            Integer empates,
            Integer derrotas,
            Integer golsPro,
            Integer golsContra,
            Integer saldoGols) {

        this.posicao = posicao;
        this.idTime = idTime;
        this.nomeTime = nomeTime;
        this.sigla = sigla;

        this.pontos = pontos;
        this.jogos = jogos;
        this.vitorias = vitorias;
        this.empates = empates;
        this.derrotas = derrotas;

        this.golsPro = golsPro;
        this.golsContra = golsContra;
        this.saldoGols = saldoGols;
    }

    // Os Getters
    public Integer getPosicao() {
        return posicao;
    }

    public Integer getIdTime() {
        return idTime;
    }

    public String getNomeTime() {
        return nomeTime;
    }

    public String getSigla() {
        return sigla;
    }

    public Integer getPontos() {
        return pontos;
    }

    public Integer getJogos() {
        return jogos;
    }

    public Integer getVitorias() {
        return vitorias;
    }

    public Integer getEmpates() {
        return empates;
    }

    public Integer getDerrotas() {
        return derrotas;
    }

    public Integer getGolsPro() {
        return golsPro;
    }

    public Integer getGolsContra() {
        return golsContra;
    }

    public Integer getSaldoGols() {
        return saldoGols;
    }
}
