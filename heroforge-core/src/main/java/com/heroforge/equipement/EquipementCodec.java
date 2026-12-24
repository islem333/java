package com.heroforge.equipement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Traduit une chaîne de décorateurs en une liste de codes (et inversement), afin de pouvoir
 * enregistrer un équipement enchanté en base de données.
 * <p>Exemple : {@code Renforcement(Renforcement(Armure de plates))} donne {@code [RENFORT, RENFORT]}.
 */
public final class EquipementCodec {

    public static final String FEU = "FEU";
    public static final String RENFORT = "RENFORT";

    private EquipementCodec() {
    }

    /** Codes des décorateurs appliqués, du plus ancien (le plus interne) au plus récent. */
    public static List<String> decorations(Equipement equipement) {
        List<String> codes = new ArrayList<>();
        Equipement courant = Objects.requireNonNull(equipement, "Équipement null");
        while (courant instanceof EquipementDecorator d) {
            codes.add(code(d));
            courant = d.equipement;
        }
        Collections.reverse(codes);
        return codes;
    }

    /** Réapplique les décorateurs, dans l'ordre, sur l'équipement de base. */
    public static Equipement reconstruire(Equipement base, List<String> codes) {
        Equipement e = Objects.requireNonNull(base, "Équipement de base null");
        if (codes == null) {
            return e;
        }
        for (String c : codes) {
            e = switch (c) {
                case FEU -> new EnchantementFeuDecorator(e);
                case RENFORT -> new RenforcementDecorator(e);
                default -> throw new IllegalArgumentException("Décoration inconnue : " + c);
            };
        }
        return e;
    }

    private static String code(EquipementDecorator d) {
        if (d instanceof EnchantementFeuDecorator) {
            return FEU;
        }
        if (d instanceof RenforcementDecorator) {
            return RENFORT;
        }
        throw new IllegalArgumentException("Décorateur non enregistrable : " + d.getClass().getSimpleName());
    }
}
