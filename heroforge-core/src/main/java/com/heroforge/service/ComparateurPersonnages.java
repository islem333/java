package com.heroforge.service;

import com.heroforge.competence.Competence;
import com.heroforge.equipement.Equipement;
import com.heroforge.model.Personnage;
import com.heroforge.model.Statistiques;

import java.util.Objects;
import java.util.stream.Collectors;

public class ComparateurPersonnages {

    private static final String FORMAT = "%-14s | %-28s | %-28s%n";

    public String comparer(Personnage a, Personnage b) {
        Objects.requireNonNull(a, "Premier personnage null");
        Objects.requireNonNull(b, "Second personnage null");
        Statistiques sa = a.getStatistiques();
        Statistiques sb = b.getStatistiques();

        StringBuilder r = new StringBuilder("=== Comparaison ===").append(System.lineSeparator());
        ligne(r, "", a.getNom(), b.getNom());
        ligne(r, "Classe", a.getClasse(), b.getClasse());
        ligne(r, "Race", a.getRace(), b.getRace());
        ligne(r, "Niveau", a.getNiveau(), b.getNiveau());
        ligne(r, "Force", sa.getForce(), sb.getForce());
        ligne(r, "Agilité", sa.getAgilite(), sb.getAgilite());
        ligne(r, "Intelligence", sa.getIntelligence(), sb.getIntelligence());
        ligne(r, "Vitalité", sa.getVitalite(), sb.getVitalite());
        ligne(r, "PV", a.getPointsDeVie(), b.getPointsDeVie());
        ligne(r, "Dégâts", a.getDegats(), b.getDegats());
        ligne(r, "Défense", a.getDefense(), b.getDefense());
        ligne(r, "Puissance", a.getPuissance(), b.getPuissance());
        ligne(r, "Équipements", equipements(a), equipements(b));
        ligne(r, "Compétences", competences(a), competences(b));
        ligne(r, "Stratégie", a.getStrategie().getNom(), b.getStrategie().getNom());

        r.append("Conclusion : ");
        int diff = a.getPuissance() - b.getPuissance();
        if (diff > 0) {
            r.append(a.getNom()).append(" est plus puissant (").append(a.getPuissance())
                    .append(" contre ").append(b.getPuissance()).append(')');
        } else if (diff < 0) {
            r.append(b.getNom()).append(" est plus puissant (").append(b.getPuissance())
                    .append(" contre ").append(a.getPuissance()).append(')');
        } else {
            r.append("égalité de puissance (").append(a.getPuissance()).append(')');
        }
        return r.toString();
    }

    private static void ligne(StringBuilder r, String libelle, Object va, Object vb) {
        r.append(String.format(FORMAT, libelle, va, vb));
    }

    private static String equipements(Personnage p) {
        return p.getEquipements().isEmpty() ? "aucun"
                : p.getEquipements().values().stream().map(Equipement::getNom).collect(Collectors.joining(", "));
    }

    private static String competences(Personnage p) {
        return p.getCompetences().isEmpty() ? "aucune"
                : p.getCompetences().stream().map(Competence::getNom).collect(Collectors.joining(", "));
    }
}
