
package com.example.campeonato.service;

import com.example.campeonato.dto.request.JogadorRequestDTO;

import com.example.campeonato.model.Jogador;
import com.example.campeonato.model.Time;

import com.example.campeonato.repository.GolRepository;
import com.example.campeonato.repository.JogadorRepository;
import com.example.campeonato.repository.TimeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
public class JogadorService {

    private final JogadorRepository jogadorRepository;
    private final TimeRepository timeRepository;
    private final GolRepository golRepository;

    public JogadorService(
            JogadorRepository jogadorRepository,
            TimeRepository timeRepository,
            GolRepository golRepository) {

        this.jogadorRepository = jogadorRepository;
        this.timeRepository = timeRepository;
        this.golRepository = golRepository;
    }

    // ==========================================
    // CONSULTAS
    // ==========================================

    // Lista todos os jogadores em ordem alfabética.
    @Transactional(readOnly = true)
    public List<Jogador> listarJogadores() {

        return jogadorRepository.findAllByOrderByNomeAsc();
    }

    // Busca um jogador pelo ID.
    @Transactional(readOnly = true)
    public Jogador buscarPorId(Integer id) {

        return jogadorRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                    "Jogador não encontrado."
                ));
    }

    // Lista os jogadores de uma equipe específica.
    @Transactional(readOnly = true)
    public List<Jogador> listarPorTime(Integer timeId) {

        if (!timeRepository.existsById(timeId)) {
            throw new NoSuchElementException(
                "Time não encontrado."
            );
        }

        return jogadorRepository.findByTime_IdOrderByNomeAsc(timeId);
    }

    // ==========================================
    // CADASTRO
    // ==========================================

    @Transactional
    public Jogador criarJogador(JogadorRequestDTO dados) {

        validarDados(dados);

        Time time = buscarTime(dados.timeId());

        verificarNumeroCamisa(
            dados.numeroCamisa(),
            time.getId(),
            null
        );

        Jogador jogador = new Jogador();

        jogador.setNome(dados.nome().trim());
        jogador.setDataNascimento(dados.dataNascimento());
        jogador.setPosicao(dados.posicao().trim());
        jogador.setNumeroCamisa(dados.numeroCamisa());
        jogador.setTime(time);

        return jogadorRepository.save(jogador);
    }

    // ==========================================
    // ATUALIZAÇÃO
    // ==========================================

    @Transactional
    public Jogador atualizarJogador(
            Integer id,
            JogadorRequestDTO dados) {

        validarDados(dados);

        Jogador jogador = buscarPorId(id);

        Time time = buscarTime(dados.timeId());

        verificarNumeroCamisa(
            dados.numeroCamisa(),
            time.getId(),
            id
        );

        jogador.setNome(dados.nome().trim());
        jogador.setDataNascimento(dados.dataNascimento());
        jogador.setPosicao(dados.posicao().trim());
        jogador.setNumeroCamisa(dados.numeroCamisa());
        jogador.setTime(time);

        return jogadorRepository.save(jogador);
    }

    // ==========================================
    // EXCLUSÃO
    // ==========================================

    @Transactional
    public void excluirJogador(Integer id) {

        Jogador jogador = buscarPorId(id);

        // Não permite excluir jogadores que possuem gols registrados.
        if (golRepository.existsByJogador_Id(id)) {

            throw new IllegalStateException(
                "Não é possível excluir este jogador, "
                + "pois ele possui gols registrados no campeonato."
            );
        }

        jogadorRepository.delete(jogador);
    }

    // ==========================================
    // VALIDAÇÕES
    // ==========================================

    private void validarDados(JogadorRequestDTO dados) {

        if (dados == null) {
            throw new IllegalArgumentException(
                "Os dados do jogador devem ser informados."
            );
        }

        if (dados.nome() == null || dados.nome().isBlank()) {
            throw new IllegalArgumentException(
                "O nome do jogador é obrigatório."
            );
        }

        if (dados.dataNascimento() == null
                || dados.dataNascimento().isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                "Informe uma data de nascimento válida."
            );
        }

        if (dados.posicao() == null || dados.posicao().isBlank()) {
            throw new IllegalArgumentException(
                "A posição do jogador é obrigatória."
            );
        }

        if (dados.numeroCamisa() == null
                || dados.numeroCamisa() <= 0) {

            throw new IllegalArgumentException(
                "O número da camisa deve ser maior que zero."
            );
        }

        if (dados.timeId() == null) {
            throw new IllegalArgumentException(
                "O time do jogador deve ser informado."
            );
        }
    }

    // Busca a equipe selecionada.
    private Time buscarTime(Integer timeId) {

        return timeRepository.findById(timeId)
                .orElseThrow(() -> new NoSuchElementException(
                    "Time não encontrado."
                ));
    }

    // Verifica se outro jogador já utiliza o mesmo número no clube.
    private void verificarNumeroCamisa(
            Integer numeroCamisa,
            Integer timeId,
            Integer jogadorAtualId) {

        List<Jogador> jogadores =
                jogadorRepository.findByTime_IdOrderByNomeAsc(timeId);

        boolean numeroDuplicado = jogadores.stream()
                .anyMatch(jogador ->

                    Objects.equals(
                        jogador.getNumeroCamisa(),
                        numeroCamisa
                    )
                    &&
                    !Objects.equals(
                        jogador.getId(),
                        jogadorAtualId
                    )
                );

        if (numeroDuplicado) {
            throw new IllegalArgumentException(
                "Já existe um jogador com esse número de camisa neste time."
            );
        }
    }
}
