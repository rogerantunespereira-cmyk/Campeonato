
package com.example.campeonato.service;

import com.example.campeonato.model.Campeonato;
import com.example.campeonato.repository.CampeonatoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CampeonatoService {

    private final CampeonatoRepository campeonatoRepository;

    public CampeonatoService(
            CampeonatoRepository campeonatoRepository) {

        this.campeonatoRepository = campeonatoRepository;
    }

    // Lista todos os campeonatos cadastrados.
    @Transactional(readOnly = true)
    public List<Campeonato> listarTodos() {

        return campeonatoRepository.findAll();
    }

    // Busca um campeonato pelo ID.
    @Transactional(readOnly = true)
    public Campeonato buscarPorId(Integer id) {

        return campeonatoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                    "Campeonato não encontrado."
                ));
    }

    // Cadastra o único campeonato permitido no sistema.
    @Transactional
    public Campeonato cadastrar(Campeonato campeonato) {

        validar(campeonato);

        if (campeonatoRepository.count() > 0) {
            throw new IllegalStateException(
                "Já existe um campeonato cadastrado."
            );
        }

        return campeonatoRepository.save(campeonato);
    }

    // Atualiza os dados do campeonato existente.
    @Transactional
    public Campeonato atualizar(
            Integer id,
            Campeonato dados) {

        validar(dados);

        Campeonato campeonato = buscarPorId(id);

        campeonato.setNome(dados.getNome().trim());
        campeonato.setAno(dados.getAno());
        campeonato.setFormato(dados.getFormato().trim());
        campeonato.setStatus(dados.getStatus().trim());
        campeonato.setDataInicio(dados.getDataInicio());
        campeonato.setDataFim(dados.getDataFim());

        return campeonatoRepository.save(campeonato);
    }

    // Valida os dados recebidos.
    private void validar(Campeonato campeonato) {

        if (campeonato == null) {
            throw new IllegalArgumentException(
                "Os dados do campeonato devem ser informados."
            );
        }

        if (campeonato.getNome() == null
                || campeonato.getNome().isBlank()) {

            throw new IllegalArgumentException(
                "O nome do campeonato é obrigatório."
            );
        }

        if (campeonato.getAno() == null
                || campeonato.getAno() <= 0) {

            throw new IllegalArgumentException(
                "Informe um ano válido."
            );
        }

        if (campeonato.getFormato() == null
                || campeonato.getFormato().isBlank()) {

            throw new IllegalArgumentException(
                "O formato do campeonato é obrigatório."
            );
        }

        if (campeonato.getStatus() == null
                || campeonato.getStatus().isBlank()) {

            throw new IllegalArgumentException(
                "O status do campeonato é obrigatório."
            );
        }

        if (campeonato.getDataInicio() != null
                && campeonato.getDataFim() != null
                && campeonato.getDataFim()
                    .isBefore(campeonato.getDataInicio())) {

            throw new IllegalArgumentException(
                "A data final não pode ser anterior à data inicial."
            );
        }
    }
}

