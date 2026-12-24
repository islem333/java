package com.heroforge.equipement;

public class RenforcementDecorator extends EquipementDecorator {

    public static final int BONUS_DEFENSE = 4;

    public RenforcementDecorator(Equipement equipement) {
        super(equipement);
    }

    @Override
    public String getNom() {
        return equipement.getNom() + " renforcé";
    }

    @Override
    public int getBonusDefense() {
        return equipement.getBonusDefense() + BONUS_DEFENSE;
    }
}
