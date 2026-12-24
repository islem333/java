package com.heroforge.service;

import com.heroforge.config.GameConfig;
import com.heroforge.model.Personnage;
import com.heroforge.observer.SujetEvenements;
import com.heroforge.observer.TypeEvenement;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SimulateurCombat {

    private static final int FREQUENCE_COMPETENCE = 3;

    private final SujetEvenements sujet;

    public SimulateurCombat(SujetEvenements sujet) {
        this.sujet = Objects.requireNonNull(sujet, "Sujet null");
    }

    public ResultatCombat combattre(Personnage a, Personnage b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Les deux combattants sont obligatoires");
        }
        if (a == b || a.getId().equals(b.getId())) {
            throw new IllegalArgumentException("Un personnage ne peut pas combattre contre lui-même");
        }

        boolean aCommence = a.getStatistiques().getAgilite() >= b.getStatistiques().getAgilite();
        Combattant premier = new Combattant(aCommence ? a : b);
        Combattant second = new Combattant(aCommence ? b : a);

        List<String> journal = new ArrayList<>();
        journal.add(a.getNom() + " (" + a.getPointsDeVie() + " PV) contre "
                + b.getNom() + " (" + b.getPointsDeVie() + " PV)");
        journal.add(premier.perso.getNom() + " attaque en premier");

        int maxTours = GameConfig.getInstance().getNbToursMax();
        int tour = 0;
        while (tour < maxTours && premier.estVivant() && second.estVivant()) {
            tour++;
            attaquer(premier, second, tour, journal);
            if (second.estVivant()) {
                attaquer(second, premier, tour, journal);
            }
        }

        return conclure(premier, second, tour, journal);
    }

    private void attaquer(Combattant attaquant, Combattant defenseur, int tour, List<String> journal) {
        Personnage att = attaquant.perso;
        Personnage def = defenseur.perso;

        int attaque = att.getDegats();
        String detail = "";
        if (tour % FREQUENCE_COMPETENCE == 0 && !att.getCompetences().isEmpty()) {
            int bonus = att.getCompetences().get(0).use(att);
            attaque += bonus;
            detail = " avec " + att.getCompetences().get(0).getNom() + " (+" + bonus + ")";
        }
        attaque = att.getStrategie().modifierAttaque(attaque);
        int defense = def.getStrategie().modifierDefense(def.getDefense());
        int dommages = Math.max(1, attaque - defense);

        defenseur.pv -= dommages;
        journal.add("Tour " + tour + " : " + att.getNom() + " attaque" + detail + " et inflige "
                + dommages + " dégâts à " + def.getNom() + " (" + Math.max(0, defenseur.pv) + " PV restants)");
    }

    private ResultatCombat conclure(Combattant c1, Combattant c2, int tours, List<String> journal) {
        Combattant gagnant;
        Combattant perdant;
        if (!c2.estVivant()) {
            gagnant = c1;
            perdant = c2;
        } else if (!c1.estVivant()) {
            gagnant = c2;
            perdant = c1;
        } else {
            long score1 = (long) c1.pv * c2.pvMax;
            long score2 = (long) c2.pv * c1.pvMax;
            journal.add("Nombre maximal de tours atteint (" + tours + ")");
            if (score1 == score2) {
                journal.add("Match nul !");
                sujet.publier(TypeEvenement.MATCH_NUL, "Match nul entre " + c1.perso.getNom()
                        + " et " + c2.perso.getNom() + " après " + tours + " tours");
                return new ResultatCombat(null, null, tours, true, journal);
            }
            gagnant = score1 > score2 ? c1 : c2;
            perdant = score1 > score2 ? c2 : c1;
        }

        journal.add(gagnant.perso.getNom() + " remporte le combat en " + tours + " tours !");
        sujet.publier(TypeEvenement.VICTOIRE, gagnant.perso.getNom() + " gagne contre "
                + perdant.perso.getNom() + " en " + tours + " tours");
        sujet.publier(TypeEvenement.DEFAITE, perdant.perso.getNom() + " est vaincu par " + gagnant.perso.getNom());
        if (gagnant.perso.gagnerNiveau()) {
            sujet.publier(TypeEvenement.MONTEE_NIVEAU,
                    gagnant.perso.getNom() + " passe au niveau " + gagnant.perso.getNiveau());
        }
        return new ResultatCombat(gagnant.perso, perdant.perso, tours, false, journal);
    }

    private static final class Combattant {
        private final Personnage perso;
        private final int pvMax;
        private int pv;

        private Combattant(Personnage perso) {
            this.perso = perso;
            this.pvMax = perso.getPointsDeVie();
            this.pv = pvMax;
        }

        private boolean estVivant() {
            return pv > 0;
        }
    }
}