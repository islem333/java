package com.heroforge.config;

public final class GameConfig {

    public static final int NIVEAU_MAX_DEFAUT = 50;
    public static final int STAT_MAX_DEFAUT = 100;
    public static final int NB_TOURS_MAX_DEFAUT = 30;
    public static final int PV_BASE_DEFAUT = 50;

    private int niveauMax;
    private int statMax;
    private int nbToursMax;
    private int pvBase;

    private GameConfig() {
        reinitialiser();
    }

    private static final class Holder {
        private static final GameConfig INSTANCE = new GameConfig();
    }

    public static GameConfig getInstance() {
        return Holder.INSTANCE;
    }

    public int getNiveauMax() {
        return niveauMax;
    }

    public int getStatMax() {
        return statMax;
    }

    public int getNbToursMax() {
        return nbToursMax;
    }

    public int getPvBase() {
        return pvBase;
    }

    public void setNiveauMax(int niveauMax) {
        if (niveauMax < 1) {
            throw new IllegalArgumentException("Le niveau maximum doit être supérieur ou égal à 1 : " + niveauMax);
        }
        this.niveauMax = niveauMax;
    }

    public void setNbToursMax(int nbToursMax) {
        if (nbToursMax < 1) {
            throw new IllegalArgumentException("Le nombre maximal de tours doit être supérieur ou égal à 1 : " + nbToursMax);
        }
        this.nbToursMax = nbToursMax;
    }

    public boolean estNiveauValide(int niveau) {
        return niveau >= 1 && niveau <= niveauMax;
    }

    public void reinitialiser() {
        niveauMax = NIVEAU_MAX_DEFAUT;
        statMax = STAT_MAX_DEFAUT;
        nbToursMax = NB_TOURS_MAX_DEFAUT;
        pvBase = PV_BASE_DEFAUT;
    }

    @Override
    public String toString() {
        return "=== Règles du jeu ===" + System.lineSeparator()
                + "Niveau maximum : " + niveauMax + System.lineSeparator()
                + "Valeur maximale d'une statistique : " + statMax + System.lineSeparator()
                + "Nombre maximal de tours d'un combat : " + nbToursMax + System.lineSeparator()
                + "Points de vie de base : " + pvBase + System.lineSeparator()
                + "PV = PV de base + vitalité x 10 + niveau x 5" + System.lineSeparator()
                + "Dégâts = attribut principal + niveau + bonus de dégâts des équipements" + System.lineSeparator()
                + "Défense = vitalité / 2 + bonus de défense des équipements" + System.lineSeparator()
                + "Puissance = PV / 10 + dégâts x 2 + défense";
    }
}