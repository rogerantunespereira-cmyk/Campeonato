
package com.example.campeonato.service;

import com.example.campeonato.model.Time;
import com.example.campeonato.repository.TimeRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TimeService {

    private final TimeRepository timeRepository;

    public TimeService(TimeRepository timeRepository) {
        this.timeRepository = timeRepository;
    }

    // Lista todos os times em ordem alfabética.
    @Transactional(readOnly = true)
    public List<Time> listarTimes() {

        return timeRepository.findAll(
            Sort.by(Sort.Direction.ASC, "nome")
        );
    }

    // Busca um time pelo seu ID.
    @Transactional(readOnly = true)
    public Time buscarPorId(Integer id) {

        return timeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                    "Time não encontrado."
                ));
    }
}
