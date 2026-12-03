package com.example.campeonato.model;

import jakarta.persistence.*;

@Entity
@Table(name = "gols")
public class Gol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_gol")
    private Integer id;

    @Column(name = "minuto", nullable = false)
    private Integer minuto;

    @Column(name = "acrescimos")
    private Integer acrescimos;

    @Column(name = "gol_contra", nullable = false)
    private boolean golContra = false;

    // Relação com Jogador
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_jogador", nullable = false)
    private Jogador jogador;

    // Relação com Partida
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_partida", nullable = false)
    private Partida partida;

    public Gol() {
    }

    // Os Getters
    public Integer getId() {
        return id;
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

    public Jogador getJogador() {
        return jogador;
    }

    public Partida getPartida() {
        return partida;
    }

    // Os Setters
    public void setMinuto(Integer minuto) {
        this.minuto = minuto;
    }

    public void setAcrescimos(Integer acrescimos) {
        this.acrescimos = acrescimos;
    }

    public void setGolContra(boolean golContra) {
        this.golContra = golContra;
    }

    public void setJogador(Jogador jogador) {
        this.jogador = jogador;
    }

    public void setPartida(Partida partida) {
        this.partida = partida;
    }
}
