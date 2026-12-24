package com.heroforge.backend.config;

import com.heroforge.backend.persistance.EvenementEntity;
import com.heroforge.backend.persistance.EvenementRepository;
import com.heroforge.observer.EvenementJeu;
import com.heroforge.observer.ObservateurJeu;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Patron Observateur : chaque événement publié par le métier (création, victoire,
 * montée de niveau...) est enregistré dans la table {@code evenement}.
 */
@Component
public class ObservateurBaseDeDonnees implements ObservateurJeu {

    private final EvenementRepository evenements;

    public ObservateurBaseDeDonnees(EvenementRepository evenements) {
        this.evenements = evenements;
    }

    @Override
    public void notifier(EvenementJeu evenement) {
        evenements.save(new EvenementEntity(evenement.type(), evenement.message(), LocalDateTime.now()));
    }
}
