package com.heroforge.equipement;

import com.heroforge.model.ClasseRpg;

public abstract class EquipementDecorator implements Equipement {

    protected final Equipement equipement;

    protected EquipementDecorator(Equipement equipement) {
        if (equipement == null) {
            throw new IllegalArgumentException("L'équipement à décorer ne peut pas être null");
        }
        this.equipement = equipement;
    }

    @Override
    public String getNom() {
        return equipement.getNom();
    }

    @Override
    public final TypeEquipement getType() {
        return equipement.getType();
    }

    @Override
    public int getBonusDegats() {
        return equipement.getBonusDegats();
    }

    @Override
    public int getBonusDefense() {
        return equipement.getBonusDefense();
    }

    @Override
    public final ClasseRpg getClasseCompatible() {
        return equipement.getClasseCompatible();
    }

    @Override
    public String toString() {
        return Equipement.decrire(this);
    }
}