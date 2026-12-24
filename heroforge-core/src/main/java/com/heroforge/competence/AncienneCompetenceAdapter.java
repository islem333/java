package com.heroforge.competence;

import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Personnage;

import java.util.Objects;

public final class AncienneCompetenceAdapter implements Competence {

    private final String nom;
    private final ClasseRpg classeRequise;
    private final AncienneCompetence ancienne;

    public AncienneCompetenceAdapter(String nom, ClasseRpg classeRequise, AncienneCompetence ancienne) {
        this.nom = Validation.nomValide(nom);
        this.classeRequise = Validation.classeValide(classeRequise);
        if (ancienne == null) {
            throw new IllegalArgumentException("La compétence à adapter ne peut pas être null");
        }
        this.ancienne = ancienne;
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public ClasseRpg getClasseRequise() {
        return classeRequise;
    }

    @Override
    public int use(Personnage lanceur) {
        Objects.requireNonNull(lanceur, "Le lanceur ne peut pas être null");
        return ancienne.executeSkill();
    }

    @Override
    public String toString() {
        return nom + " (compétence héritée, valeur fixe)";
    }
}