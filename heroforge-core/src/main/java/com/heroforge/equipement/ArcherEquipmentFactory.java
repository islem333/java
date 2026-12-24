package com.heroforge.equipement;

import com.heroforge.model.ClasseRpg;

public class ArcherEquipmentFactory implements EquipmentFactory {

    @Override
    public Equipement creerArme() {
        return new EquipementBase("Arc long", TypeEquipement.ARME, 8, 0, ClasseRpg.ARCHER);
    }

    @Override
    public Equipement creerArmure() {
        return new EquipementBase("Cuirasse de cuir", TypeEquipement.ARMURE, 0, 4, ClasseRpg.ARCHER);
    }
}
