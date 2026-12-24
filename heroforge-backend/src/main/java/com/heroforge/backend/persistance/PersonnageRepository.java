package com.heroforge.backend.persistance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PersonnageRepository extends JpaRepository<PersonnageEntity, Long> {

    List<PersonnageEntity> findAllByOrderByIdAsc();

    @Query("select coalesce(max(p.niveau), 0) from PersonnageEntity p")
    int niveauLePlusEleve();
}
