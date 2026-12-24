package com.heroforge.equipement;

import com.heroforge.model.ClasseRpg;

public class MageEquipmentFactory implements EquipmentFactory {

    @Override
    public Equipement creerArme() {
        return new EquipementBase("Bâton magique", TypeEquipement.ARME, 9, 0, ClasseRpg.MAGE);
    }

    @Override
    public Equipement creerArmure() {
        return new EquipementBase("Robe magique", TypeEquipement.ARMURE, 0, 3, ClasseRpg.MAGE);
    }
}
