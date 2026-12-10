package com.example.campeonato.model;

import jakarta.persistence.*;

@Entity
@Table(name = "times")
public class Time {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_time")
    private Integer id;

    @Column(name = "nome_time", nullable = false)
    private String nome;

    @Column(name = "sigla")
    private String sigla;

    @Column(name = "cidade")
    private String cidade;

    // Relação com Campeonato
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_campeonato", nullable = false)
    private Campeonato campeonato;

    // Relação com Tecnico
    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "id_tecnico", unique = true)
    private Tecnico tecnico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estadio")
    private Estadio estadio;

    public Time() {
    }

    // Os Getters
    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getSigla() {
        return sigla;
    }

    public String getCidade() {
        return cidade;
    }

    public Campeonato getCampeonato() {
        return campeonato;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public Estadio getEstadio() {
    return estadio;
    }

    // Os Setters
    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setSigla(String sigla) {
        this.sigla = sigla;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public void setCampeonato(Campeonato campeonato) {
        this.campeonato = campeonato;
    }

    public void setTecnico(Tecnico tecnico) {
        this.tecnico = tecnico;
    }

    public void setEstadio(Estadio estadio) {
        this.estadio = estadio;
    }
}