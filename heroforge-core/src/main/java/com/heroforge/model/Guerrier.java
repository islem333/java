package com.heroforge.model;


public class Guerrier extends Personnage {

    public Guerrier(String nom, Race race, int niveau, Statistiques statistiques) {
        super(nom, race, niveau, statistiques);
    }

    protected Guerrier(Guerrier autre) {
        super(autre);
    }

    @Override
    public ClasseRpg getClasse() {
        return ClasseRpg.GUERRIER;
    }

    @Override
    protected int getAttributPrincipal() {
        return getStatistiques().getForce();
    }

    @Override
    public Guerrier copier() {
        return new Guerrier(this);
    }
}
