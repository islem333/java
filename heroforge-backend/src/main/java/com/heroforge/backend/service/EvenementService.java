package com.heroforge.backend.service;

import com.heroforge.api.EvenementDto;
import com.heroforge.backend.persistance.EvenementRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EvenementService {

    private final EvenementRepository repository;

    public EvenementService(EvenementRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<EvenementDto> lister() {
        return repository.findAllByOrderByIdAsc().stream()
                .map(e -> new EvenementDto(e.getId(), e.getType(), e.getMessage(), e.getDate().toString()))
                .toList();
    }

    public void vider() {
        repository.deleteAllInBatch();
    }
}
