package com.heroforge.equipement;

import com.heroforge.model.ClasseRpg;

public interface Equipement {

    String getNom();

    TypeEquipement getType();

    int getBonusDegats();

    int getBonusDefense();

    ClasseRpg getClasseCompatible();

    static String decrire(Equipement e) {
        StringBuilder sb = new StringBuilder(e.getNom()).append(" (").append(e.getType());
        if (e.getBonusDegats() != 0) {
            sb.append(", +").append(e.getBonusDegats()).append(" dégâts");
        }
        if (e.getBonusDefense() != 0) {
            sb.append(", +").append(e.getBonusDefense()).append(" défense");
        }
        return sb.append(')').toString();
    }
}