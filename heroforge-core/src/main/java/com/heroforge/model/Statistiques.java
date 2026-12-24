package com.heroforge.model;

import com.heroforge.config.GameConfig;
import com.heroforge.model.exception.StatistiqueInvalideException;

import java.util.Objects;


public final class Statistiques {

    private int force;
    private int agilite;
    private int intelligence;
    private int vitalite;

    /**
     * @throws StatistiqueInvalideException si une valeur sort de [0 ; statMax]
     */
    public Statistiques(int force, int agilite, int intelligence, int vitalite) {
        setForce(force);
        setAgilite(agilite);
        setIntelligence(intelligence);
        setVitalite(vitalite);
    }


    public Statistiques(Statistiques autre) {
        this(Objects.requireNonNull(autre, "Statistiques à copier null").force,
                autre.agilite, autre.intelligence, autre.vitalite);
    }

    public int getForce() {
        return force;
    }

    public void setForce(int force) {
        this.force = verifier(force, "force");
    }

    public int getAgilite() {
        return agilite;
    }

    public void setAgilite(int agilite) {
        this.agilite = verifier(agilite, "agilité");
    }

    public int getIntelligence() {
        return intelligence;
    }

    public void setIntelligence(int intelligence) {
        this.intelligence = verifier(intelligence, "intelligence");
    }

    public int getVitalite() {
        return vitalite;
    }

    public void setVitalite(int vitalite) {
        this.vitalite = verifier(vitalite, "vitalité");
    }

    private static int verifier(int valeur, String nom) {
        int max = GameConfig.getInstance().getStatMax();
        if (valeur < 0 || valeur > max) {
            throw new StatistiqueInvalideException(
                    "La " + nom + " doit être comprise entre 0 et " + max + " (reçu : " + valeur + ")");
        }
        return valeur;
    }


    public Statistiques plus(Statistiques autre) {
        Objects.requireNonNull(autre, "Statistiques à ajouter null");
        int max = GameConfig.getInstance().getStatMax();
        return new Statistiques(
                Math.min(force + autre.force, max),
                Math.min(agilite + autre.agilite, max),
                Math.min(intelligence + autre.intelligence, max),
                Math.min(vitalite + autre.vitalite, max));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Statistiques s)) {
            return false;
        }
        return force == s.force && agilite == s.agilite
                && intelligence == s.intelligence && vitalite == s.vitalite;
    }

    @Override
    public int hashCode() {
        return Objects.hash(force, agilite, intelligence, vitalite);
    }

    @Override
    public String toString() {
        return "Force " + force + ", Agilité " + agilite
                + ", Intelligence " + intelligence + ", Vitalité " + vitalite;
    }
}
