package com.example.campeonato.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer id;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(
        name = "email",
        nullable = false,
        unique = true,
        length = 150
    )
    private String email;

    // Armazena o hash da senha ( hash = criptografia de senha )
    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    @Column(name = "perfil", nullable = false, length = 20)
    private String perfil = "USUARIO";

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    // Relação opcional com Time
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_time_coracao")
    private Time timeDoCoracao;

    public Usuario() {
    }

    // Isso define valores automáticos antes do cadastro
    @PrePersist
    public void prePersist() {

        if (this.dataCadastro == null) {
            this.dataCadastro = LocalDateTime.now();
        }

        if (this.perfil == null || this.perfil.isBlank()) {
            this.perfil = "USUARIO";
        }
    }

    // Os Getters
    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public String getPerfil() {
        return perfil;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public Time getTimeDoCoracao() {
        return timeDoCoracao;
    }

    // Os Setters
    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }

    public void setTimeDoCoracao(Time timeDoCoracao) {
        this.timeDoCoracao = timeDoCoracao;
    }
}
