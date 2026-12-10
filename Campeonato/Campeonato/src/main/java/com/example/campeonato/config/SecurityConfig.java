
package com.example.campeonato.config;

import com.example.campeonato.model.Usuario;
import com.example.campeonato.repository.UsuarioRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

import org.springframework.http.HttpStatus;

@Configuration
public class SecurityConfig {

    // Protege as senhas utilizando BCrypt.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Busca os usuários cadastrados no MySQL pelo e-mail.
    @Bean
    public UserDetailsService userDetailsService(
            UsuarioRepository usuarioRepository) {

        return email -> {

            Usuario usuario = usuarioRepository
                    .findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuário não encontrado."
                    ));

            String perfil = "ADMIN".equalsIgnoreCase(usuario.getPerfil())
                    ? "ADMIN"
                    : "USUARIO";

            return User.withUsername(usuario.getEmail())
                    .password(usuario.getSenhaHash())
                    .roles(perfil)
                    .build();
        };
    }

    // Disponibiliza o gerenciador de autenticação.
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    // Armazena a autenticação na sessão HTTP.
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // Define quais áreas do sistema exigem autenticação.
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository)
            throws Exception {

        http
            .securityContext(context -> context
                .securityContextRepository(securityContextRepository)
            )

            // Proteção contra requisições CSRF.
            .csrf(csrf -> csrf
                .csrfTokenRepository(
                    org.springframework.security.web.csrf.CookieCsrfTokenRepository
                        .withHttpOnlyFalse()
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Cadastro e login são públicos.
                .requestMatchers(
                    "/api/auth/registrar",
                    "/api/auth/login",
                    "/api/auth/csrf"
                ).permitAll()

                // Perfil e logout exigem autenticação.
                .requestMatchers(
                    "/api/usuarios/**",
                    "/api/auth/logout"
                ).authenticated()

                // Administração das notícias.
                .requestMatchers(
                    "/api/noticias/administracao/**"
                ).hasRole("ADMIN")

                // Consultas públicas.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/**"
                ).permitAll()

                // Demais operações da API exigem administrador.
                .requestMatchers("/api/**").hasRole("ADMIN")

                .anyRequest().permitAll()
            )

            // Utilizaremos nosso próprio Controller para o login.
            .formLogin(form -> form.disable())

            // Não utilizaremos autenticação HTTP Basic.
            .httpBasic(basic -> basic.disable())

            // Devolve 401 em vez de redirecionar para uma página de login.
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                )
            );

        return http.build();
    }
}

