package com.heroforge.model;


public class Mage extends Personnage {

    public Mage(String nom, Race race, int niveau, Statistiques statistiques) {
        super(nom, race, niveau, statistiques);
    }

    protected Mage(Mage autre) {
        super(autre);
    }

    @Override
    public ClasseRpg getClasse() {
        return ClasseRpg.MAGE;
    }

    @Override
    protected int getAttributPrincipal() {
        return getStatistiques().getIntelligence();
    }

    @Override
    public Mage copier() {
        return new Mage(this);
    }
}
