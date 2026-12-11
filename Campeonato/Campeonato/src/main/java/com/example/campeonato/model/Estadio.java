package com.example.campeonato.model;

import jakarta.persistence.*;

@Entity
@Table(name = "estadios")
public class Estadio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estadio")
    private Integer id;

    @Column(name = "nome")
    private String nomeEstadio;

    @Column(name = "cidade", nullable = false)
    private String cidade;

    @Column(name = "capacidade")
    private Integer capacidade;

    // Construtor sem Nada
    public Estadio() {
    }

    // Os Getters
    public Integer getId() {
        return id;
    }

    public String getNomeEstadio() {
        return nomeEstadio;
    }

    public String getCidade() {
        return cidade;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    // Os Setters
    public void setNomeEstadio(String nomeEstadio) {
        this.nomeEstadio = nomeEstadio;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public void setCapacidade(Integer capacidade) {
        this.capacidade = capacidade;
    }
}
