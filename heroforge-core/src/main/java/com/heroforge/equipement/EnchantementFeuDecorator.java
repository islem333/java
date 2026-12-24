package com.heroforge.equipement;

public class EnchantementFeuDecorator extends EquipementDecorator {

    public static final int BONUS_DEGATS = 5;

    public EnchantementFeuDecorator(Equipement equipement) {
        super(equipement);
    }

    @Override
    public String getNom() {
        return equipement.getNom() + " de feu";
    }

    @Override
    public int getBonusDegats() {
        return equipement.getBonusDegats() + BONUS_DEGATS;
    }
}
