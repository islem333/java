package com.heroforge.backend.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvenementRepository extends JpaRepository<EvenementEntity, Long> {

    List<EvenementEntity> findAllByOrderByIdAsc();
}
