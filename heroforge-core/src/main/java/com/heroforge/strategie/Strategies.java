package com.heroforge.strategie;

import java.util.List;

/** Registre des stratégies disponibles, retrouvées par leur nom. */
public final class Strategies {

    private static final List<StrategieCombat> TOUTES =
            List.of(new StrategieEquilibree(), new StrategieOffensive(), new StrategieDefensive());

    private Strategies() {
    }

    public static List<StrategieCombat> toutes() {
        return TOUTES;
    }

    public static List<String> noms() {
        return TOUTES.stream().map(StrategieCombat::getNom).toList();
    }

    public static StrategieCombat parNom(String nom) {
        if (nom == null || nom.isBlank()) {
            return TOUTES.get(0);
        }
        return TOUTES.stream()
                .filter(s -> s.getNom().equalsIgnoreCase(nom.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Stratégie inconnue : " + nom
                        + " (valeurs possibles : " + String.join(", ", noms()) + ")"));
    }
}
