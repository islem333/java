package com.heroforge.api;

import com.heroforge.equipement.TypeEquipement;
import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Race;

import java.util.List;
import java.util.Optional;

/** Vue d'un personnage renvoyée par l'API, valeurs calculées comprises. */
public record PersonnageDto(Long id, String nom, ClasseRpg classe, Race race, int niveau,
                            StatistiquesDto statistiques, int pointsDeVie, int degats, int defense,
                            int puissance, String strategie, List<EquipementDto> equipements,
                            List<String> competences) {

    public Optional<EquipementDto> equipement(TypeEquipement type) {
        return equipements == null ? Optional.empty()
                : equipements.stream().filter(e -> e.type() == type).findFirst();
    }

    public boolean possede(String competence) {
        return competences != null && competences.stream().anyMatch(c -> c.equalsIgnoreCase(competence));
    }
}
