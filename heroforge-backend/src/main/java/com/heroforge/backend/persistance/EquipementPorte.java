package com.heroforge.backend.persistance;

import com.heroforge.equipement.TypeEquipement;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.Arrays;
import java.util.List;

/**
 * Équipement porté par un personnage, tel qu'il est stocké en base.
 * Seuls le type et les décorations sont enregistrés : l'objet de base est recréé
 * par la fabrique d'équipements de la classe, puis les décorateurs sont réappliqués.
 */
@Embeddable
public class EquipementPorte {

    @Enumerated(EnumType.STRING)
    @Column(name = "type_equipement", nullable = false, length = 10)
    private TypeEquipement type;

    /** Codes séparés par des virgules, ex. "FEU,FEU" (vide si aucune amélioration). */
    @Column(name = "decorations", nullable = false, length = 255)
    private String decorations = "";

    protected EquipementPorte() {
        // requis par JPA
    }

    public EquipementPorte(TypeEquipement type, List<String> decorations) {
        this.type = type;
        this.decorations = decorations == null ? "" : String.join(",", decorations);
    }

    public EquipementPorte copie() {
        EquipementPorte c = new EquipementPorte();
        c.type = type;
        c.decorations = decorations;
        return c;
    }

    public TypeEquipement getType() {
        return type;
    }

    public List<String> getListeDecorations() {
        if (decorations == null || decorations.isBlank()) {
            return List.of();
        }
        return Arrays.stream(decorations.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
