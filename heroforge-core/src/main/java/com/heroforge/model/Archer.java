package com.heroforge.model;


public class Archer extends Personnage {

    public Archer(String nom, Race race, int niveau, Statistiques statistiques) {
        super(nom, race, niveau, statistiques);
    }

    protected Archer(Archer autre) {
        super(autre);
    }

    @Override
    public ClasseRpg getClasse() {
        return ClasseRpg.ARCHER;
    }

    @Override
    protected int getAttributPrincipal() {
        return getStatistiques().getAgilite();
    }

    @Override
    public Archer copier() {
        return new Archer(this);
    }
}
