package com.heroforge.model;

public enum Race {

    HUMAIN("Humain", 1, 1, 1, 1),
    ELFE("Elfe", 0, 2, 2, 0),
    NAIN("Nain", 2, 0, 0, 3),
    ORC("Orc", 3, 0, 0, 2);

    private final String libelle;
    private final int force;
    private final int agilite;
    private final int intelligence;
    private final int vitalite;

    Race(String libelle, int force, int agilite, int intelligence, int vitalite) {
        this.libelle = libelle;
        this.force = force;
        this.agilite = agilite;
        this.intelligence = intelligence;
        this.vitalite = vitalite;
    }


    public Statistiques bonus() {
        return new Statistiques(force, agilite, intelligence, vitalite);
    }

    @Override
    public String toString() {
        return libelle;
    }
}
