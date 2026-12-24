package com.heroforge.api;

import com.heroforge.equipement.TypeEquipement;

import java.util.List;

/** Équipement porté ; {@code decorations} liste les améliorations (FEU, RENFORT). */
public record EquipementDto(TypeEquipement type, String nom, int bonusDegats, int bonusDefense,
                            List<String> decorations) {
}
