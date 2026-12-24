package com.heroforge.factory;

import com.heroforge.equipement.AssassinEquipmentFactory;
import com.heroforge.equipement.EquipmentFactory;
import com.heroforge.model.Assassin;
import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Personnage;
import com.heroforge.model.Race;
import com.heroforge.model.Statistiques;

public class AssassinFactory extends PersonnageFactory {

    @Override
    protected Personnage creerPersonnage(String nom, Race race) {
        Statistiques base = new Statistiques(6, 12, 3, 5);
        return new Assassin(nom, race, 1, base.plus(race.bonus()));
    }

    @Override
    public ClasseRpg getClasse() {
        return ClasseRpg.ASSASSIN;
    }

    @Override
    public EquipmentFactory getFabriqueEquipements() {
        return new AssassinEquipmentFactory();
    }
}
