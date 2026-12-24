package com.heroforge.competence;

import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Personnage;

public interface Competence {

    String getNom();

    ClasseRpg getClasseRequise();

    int use(Personnage lanceur);
}