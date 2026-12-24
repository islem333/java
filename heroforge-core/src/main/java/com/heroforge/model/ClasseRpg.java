package com.heroforge.model;


public enum ClasseRpg {

    GUERRIER("Guerrier"),
    MAGE("Mage"),
    ARCHER("Archer"),
    ASSASSIN("Assassin");

    private final String libelle;

    ClasseRpg(String libelle) {
        this.libelle = libelle;
    }


    @Override
    public String toString() {
        return libelle;
    }
}
