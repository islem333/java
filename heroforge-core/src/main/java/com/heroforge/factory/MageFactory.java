package com.heroforge.factory;

import com.heroforge.equipement.EquipmentFactory;
import com.heroforge.equipement.MageEquipmentFactory;
import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Mage;
import com.heroforge.model.Personnage;
import com.heroforge.model.Race;
import com.heroforge.model.Statistiques;

public class MageFactory extends PersonnageFactory {

    @Override
    protected Personnage creerPersonnage(String nom, Race race) {
        Statistiques base = new Statistiques(2, 4, 12, 5);
        return new Mage(nom, race, 1, base.plus(race.bonus()));
    }

    @Override
    public ClasseRpg getClasse() {
        return ClasseRpg.MAGE;
    }

    @Override
    public EquipmentFactory getFabriqueEquipements() {
        return new MageEquipmentFactory();
    }
}
