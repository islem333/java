package com.heroforge.factory;

import com.heroforge.equipement.EquipmentFactory;
import com.heroforge.equipement.GuerrierEquipmentFactory;
import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Guerrier;
import com.heroforge.model.Personnage;
import com.heroforge.model.Race;
import com.heroforge.model.Statistiques;

public class GuerrierFactory extends PersonnageFactory {

    @Override
    protected Personnage creerPersonnage(String nom, Race race) {
        Statistiques base = new Statistiques(10, 5, 2, 8);
        return new Guerrier(nom, race, 1, base.plus(race.bonus()));
    }

    @Override
    public ClasseRpg getClasse() {
        return ClasseRpg.GUERRIER;
    }

    @Override
    public EquipmentFactory getFabriqueEquipements() {
        return new GuerrierEquipmentFactory();
    }
}
