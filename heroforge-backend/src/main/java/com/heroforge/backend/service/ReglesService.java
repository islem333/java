package com.heroforge.backend.service;

import com.heroforge.api.ReglesDto;
import com.heroforge.backend.persistance.PersonnageRepository;
import com.heroforge.backend.persistance.ReglesEntity;
import com.heroforge.backend.persistance.ReglesRepository;
import com.heroforge.config.GameConfig;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Règles du jeu : le singleton GameConfig, sauvegardé en base pour survivre aux redémarrages. */
@Service
@Transactional
public class ReglesService {

    private final ReglesRepository repository;
    private final PersonnageRepository personnages;
    private final GameConfig config;

    public ReglesService(ReglesRepository repository, PersonnageRepository personnages, GameConfig config) {
        this.repository = repository;
        this.personnages = personnages;
        this.config = config;
    }

    @Transactional(readOnly = true)
    public ReglesDto lire() {
        return new ReglesDto(config.getNiveauMax(), config.getStatMax(), config.getNbToursMax(), config.getPvBase());
    }

    public ReglesDto modifier(ReglesDto nouvelles) {
        if (nouvelles == null) {
            throw new IllegalArgumentException("Règles manquantes");
        }
        int plusHaut = personnages.niveauLePlusEleve();
        if (nouvelles.niveauMax() < plusHaut) {
            throw new IllegalArgumentException("Le niveau maximum ne peut pas être inférieur à " + plusHaut
                    + " (niveau du personnage le plus avancé)");
        }
        config.setNiveauMax(nouvelles.niveauMax());
        config.setNbToursMax(nouvelles.nbToursMax());
        sauvegarder();
        return lire();
    }

    public ReglesDto reinitialiser() {
        int plusHaut = personnages.niveauLePlusEleve();
        if (GameConfig.NIVEAU_MAX_DEFAUT < plusHaut) {
            throw new IllegalArgumentException("Impossible : un personnage dépasse le niveau "
                    + GameConfig.NIVEAU_MAX_DEFAUT);
        }
        config.reinitialiser();
        sauvegarder();
        return lire();
    }

    /** Appelé au démarrage du serveur. */
    public void chargerDepuisBase() {
        repository.findById(ReglesEntity.ID_UNIQUE).ifPresent(r -> {
            config.setNiveauMax(r.getNiveauMax());
            config.setNbToursMax(r.getNbToursMax());
        });
    }

    private void sauvegarder() {
        ReglesEntity r = repository.findById(ReglesEntity.ID_UNIQUE)
                .orElseGet(() -> new ReglesEntity(config.getNiveauMax(), config.getNbToursMax()));
        r.setNiveauMax(config.getNiveauMax());
        r.setNbToursMax(config.getNbToursMax());
        repository.save(r);
    }
}
