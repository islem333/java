package com.heroforge.competence;

import com.heroforge.model.ClasseRpg;

final class Validation {

    private Validation() {
    }

    static String nomValide(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom d'une compétence ne peut pas être vide");
        }
        return nom.trim();
    }

    static ClasseRpg classeValide(ClasseRpg classe) {
        if (classe == null) {
            throw new IllegalArgumentException("La classe requise d'une compétence ne peut pas être null");
        }
        return classe;
    }
}
