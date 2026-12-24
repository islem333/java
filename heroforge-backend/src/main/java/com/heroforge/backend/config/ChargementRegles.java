package com.heroforge.backend.config;

import com.heroforge.backend.service.ReglesService;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Au démarrage, recharge dans GameConfig les règles enregistrées en base. */
@Component
public class ChargementRegles implements ApplicationRunner {

    private final ReglesService regles;

    public ChargementRegles(ReglesService regles) {
        this.regles = regles;
    }

    @Override
    public void run(ApplicationArguments args) {
        regles.chargerDepuisBase();
    }
}
