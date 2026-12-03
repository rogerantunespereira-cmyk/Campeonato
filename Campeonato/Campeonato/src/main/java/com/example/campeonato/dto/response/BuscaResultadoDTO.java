
package com.example.campeonato.dto.response;

public class BuscaResultadoDTO {

    private String tipo;

    private Integer id;

    private String nome;

    private String detalhe;

    // Construtor
    public BuscaResultadoDTO(
            String tipo,
            Integer id,
            String nome,
            String detalhe) {

        this.tipo = tipo;
        this.id = id;
        this.nome = nome;
        this.detalhe = detalhe;
    }

    // Os Getters
    public String getTipo() {
        return tipo;
    }

    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDetalhe() {
        return detalhe;
    }
}
