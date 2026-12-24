package com.heroforge.api;

import java.util.List;

/** Résultat d'un combat, avec les PV de départ pour rejouer le combat côté client. */
public record CombatDto(Long premierId, String nomPremier, int pvPremier,
                        Long secondId, String nomSecond, int pvSecond,
                        Long gagnantId, String gagnant, int tours, boolean egalite,
                        List<String> journal) {
}
