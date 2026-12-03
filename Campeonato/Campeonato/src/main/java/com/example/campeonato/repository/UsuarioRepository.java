package com.example.campeonato.repository;

import com.example.campeonato.model.Usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // O Método para buscar o usuário pelo e-mail
    Optional<Usuario> findByEmailIgnoreCase(String email);

    // O Método para verificar se já existe uma conta com esse e-mail
    boolean existsByEmailIgnoreCase(String email);

}
