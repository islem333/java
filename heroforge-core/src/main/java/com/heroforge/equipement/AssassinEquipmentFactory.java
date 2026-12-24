package com.heroforge.equipement;

import com.heroforge.model.ClasseRpg;

public class AssassinEquipmentFactory implements EquipmentFactory {

    @Override
    public Equipement creerArme() {
        return new EquipementBase("Dague empoisonnée", TypeEquipement.ARME, 7, 0, ClasseRpg.ASSASSIN);
    }

    @Override
    public Equipement creerArmure() {
        return new EquipementBase("Tenue d'ombre", TypeEquipement.ARMURE, 0, 3, ClasseRpg.ASSASSIN);
    }
}
