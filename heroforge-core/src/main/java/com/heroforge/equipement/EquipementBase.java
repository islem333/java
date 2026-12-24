package com.heroforge.equipement;

import com.heroforge.model.ClasseRpg;

public final class EquipementBase implements Equipement {

    private final String nom;
    private final TypeEquipement type;
    private final int bonusDegats;
    private final int bonusDefense;
    private final ClasseRpg classe;

    public EquipementBase(String nom, TypeEquipement type, int bonusDegats, int bonusDefense, ClasseRpg classe) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'équipement ne peut pas être vide");
        }
        if (type == null || classe == null) {
            throw new IllegalArgumentException("Le type et la classe de l'équipement sont obligatoires");
        }
        if (bonusDegats < 0 || bonusDefense < 0) {
            throw new IllegalArgumentException("Les bonus ne peuvent pas être négatifs");
        }
        if (type == TypeEquipement.ARME && bonusDefense != 0) {
            throw new IllegalArgumentException("Une arme n'apporte pas de défense");
        }
        if (type == TypeEquipement.ARMURE && bonusDegats != 0) {
            throw new IllegalArgumentException("Une armure n'apporte pas de dégâts");
        }
        this.nom = nom.trim();
        this.type = type;
        this.bonusDegats = bonusDegats;
        this.bonusDefense = bonusDefense;
        this.classe = classe;
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public TypeEquipement getType() {
        return type;
    }

    @Override
    public int getBonusDegats() {
        return bonusDegats;
    }

    @Override
    public int getBonusDefense() {
        return bonusDefense;
    }

    @Override
    public ClasseRpg getClasseCompatible() {
        return classe;
    }

    @Override
    public String toString() {
        return Equipement.decrire(this);
    }
}