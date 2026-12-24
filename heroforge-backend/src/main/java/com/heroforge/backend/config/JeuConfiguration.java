package com.heroforge.backend.config;

import com.heroforge.config.GameConfig;
import com.heroforge.observer.SujetEvenements;
import com.heroforge.service.ComparateurPersonnages;
import com.heroforge.service.SimulateurCombat;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Expose les objets du module core comme beans Spring. */
@Configuration
public class JeuConfiguration {

    @Bean
    public SujetEvenements sujetEvenements(ObservateurBaseDeDonnees observateurBd) {
        SujetEvenements sujet = new SujetEvenements();
        sujet.abonner(observateurBd);
        return sujet;
    }

    @Bean
    public SimulateurCombat simulateurCombat(SujetEvenements sujet) {
        return new SimulateurCombat(sujet);
    }

    @Bean
    public ComparateurPersonnages comparateurPersonnages() {
        return new ComparateurPersonnages();
    }

    @Bean
    public GameConfig gameConfig() {
        return GameConfig.getInstance();
    }
}
