package com.heroforge.equipement;
public enum TypeEquipement {

    ARME("Arme"),
    ARMURE("Armure");

    private final String libelle;

    TypeEquipement(String libelle) {
        this.libelle = libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
