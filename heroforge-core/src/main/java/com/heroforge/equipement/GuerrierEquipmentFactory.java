package com.heroforge.equipement;

import com.heroforge.model.ClasseRpg;

public class GuerrierEquipmentFactory implements EquipmentFactory {

    @Override
    public Equipement creerArme() {
        return new EquipementBase("Épée longue", TypeEquipement.ARME, 8, 0, ClasseRpg.GUERRIER);
    }

    @Override
    public Equipement creerArmure() {
        return new EquipementBase("Armure de plates", TypeEquipement.ARMURE, 0, 8, ClasseRpg.GUERRIER);
    }
}
