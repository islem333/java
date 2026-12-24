package com.heroforge.factory;

import com.heroforge.model.ClasseRpg;

import java.util.EnumMap;
import java.util.Map;

public final class Fabriques {

    private static final Map<ClasseRpg, PersonnageFactory> REGISTRE = new EnumMap<>(ClasseRpg.class);

    static {
        enregistrer(new GuerrierFactory());
        enregistrer(new MageFactory());
        enregistrer(new ArcherFactory());
        enregistrer(new AssassinFactory());
    }

    private Fabriques() {
    }

    public static PersonnageFactory enregistrer(PersonnageFactory fabrique) {
        if (fabrique == null || fabrique.getClasse() == null) {
            throw new IllegalArgumentException("Fabrique invalide");
        }
        return REGISTRE.put(fabrique.getClasse(), fabrique);
    }

    public static PersonnageFactory pour(ClasseRpg classe) {
        PersonnageFactory fabrique = REGISTRE.get(classe);
        if (fabrique == null) {
            throw new IllegalArgumentException("Aucune fabrique pour la classe : " + classe);
        }
        return fabrique;
    }
}