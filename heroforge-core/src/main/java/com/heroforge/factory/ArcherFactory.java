package com.heroforge.factory;

import com.heroforge.equipement.ArcherEquipmentFactory;
import com.heroforge.equipement.EquipmentFactory;
import com.heroforge.model.Archer;
import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Personnage;
import com.heroforge.model.Race;
import com.heroforge.model.Statistiques;

public class ArcherFactory extends PersonnageFactory {

    @Override
    protected Personnage creerPersonnage(String nom, Race race) {
        Statistiques base = new Statistiques(5, 11, 3, 6);
        return new Archer(nom, race, 1, base.plus(race.bonus()));
    }

    @Override
    public ClasseRpg getClasse() {
        return ClasseRpg.ARCHER;
    }

    @Override
    public EquipmentFactory getFabriqueEquipements() {
        return new ArcherEquipmentFactory();
    }
}
