package com.heroforge.competence;

import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Personnage;

import java.util.Objects;


public final class CompetenceSimple implements Competence {

    private final String nom;
    private final ClasseRpg classeRequise;
    private final int puissance;

    public CompetenceSimple(String nom, ClasseRpg classeRequise, int puissance) {
        this.nom = Validation.nomValide(nom);
        this.classeRequise = Validation.classeValide(classeRequise);
        if (puissance < 0) {
            throw new IllegalArgumentException("La puissance ne peut pas être négative : " + puissance);
        }
        this.puissance = puissance;
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public ClasseRpg getClasseRequise() {
        return classeRequise;
    }

    public int getPuissance() {
        return puissance;
    }

    @Override
    public int use(Personnage lanceur) {
        Objects.requireNonNull(lanceur, "Le lanceur ne peut pas être null");
        return puissance + lanceur.getNiveau();
    }

    @Override
    public String toString() {
        return nom + " (puissance " + puissance + " + niveau)";
    }
}
