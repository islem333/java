package com.heroforge.model;


public class Assassin extends Personnage {

    public Assassin(String nom, Race race, int niveau, Statistiques statistiques) {
        super(nom, race, niveau, statistiques);
    }

    protected Assassin(Assassin autre) {
        super(autre);
    }

    @Override
    public ClasseRpg getClasse() {
        return ClasseRpg.ASSASSIN;
    }

    @Override
    protected int getAttributPrincipal() {
        Statistiques s = getStatistiques();
        return (s.getAgilite() + s.getForce()) / 2 + 2;
    }

    @Override
    public Assassin copier() {
        return new Assassin(this);
    }
}
