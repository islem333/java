package com.heroforge.builder;

import com.heroforge.config.GameConfig;
import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Personnage;
import com.heroforge.model.Race;
import com.heroforge.strategie.StrategieOffensive;

public class DirecteurPersonnage {

    public Personnage construireHerosDebutant(String nom, ClasseRpg classe) {
        return new PersonnageBuilder(classe).nom(nom).race(Race.HUMAIN).niveau(1).build();
    }

    public Personnage construireBoss(String nom, ClasseRpg classe) {
        return new PersonnageBuilder(classe)
                .nom(nom)
                .race(Race.ORC)
                .niveau(GameConfig.getInstance().getNiveauMax())
                .strategie(new StrategieOffensive())
                .build();
    }
}