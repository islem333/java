package com.heroforge.competence;

import com.heroforge.model.ClasseRpg;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;


public final class CompetenceCatalogue {

    private static final Map<ClasseRpg, List<Competence>> CATALOGUE = new EnumMap<>(ClasseRpg.class);

    static {
        CATALOGUE.put(ClasseRpg.GUERRIER, List.of(
                new CompetenceSimple("Frappe puissante", ClasseRpg.GUERRIER, 6),
                new CompetenceSimple("Cri de guerre", ClasseRpg.GUERRIER, 3),
                new AncienneCompetenceAdapter("Coup héroïque", ClasseRpg.GUERRIER, new CompetenceHeritee(10))));
        CATALOGUE.put(ClasseRpg.MAGE, List.of(
                new CompetenceSimple("Boule de feu", ClasseRpg.MAGE, 9),
                new CompetenceSimple("Éclair", ClasseRpg.MAGE, 6)));
        CATALOGUE.put(ClasseRpg.ARCHER, List.of(
                new CompetenceSimple("Tir précis", ClasseRpg.ARCHER, 7),
                new CompetenceSimple("Pluie de flèches", ClasseRpg.ARCHER, 8)));
        CATALOGUE.put(ClasseRpg.ASSASSIN, List.of(
                new CompetenceSimple("Attaque sournoise", ClasseRpg.ASSASSIN, 8),
                new CompetenceSimple("Lame empoisonnée", ClasseRpg.ASSASSIN, 5)));
    }

    private CompetenceCatalogue() {
    }

    public static List<Competence> pour(ClasseRpg classe) {
        if (classe == null) {
            throw new IllegalArgumentException("La classe ne peut pas être null");
        }
        return CATALOGUE.getOrDefault(classe, Collections.emptyList());
    }
}
