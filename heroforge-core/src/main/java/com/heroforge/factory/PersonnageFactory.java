package com.heroforge.factory;

import com.heroforge.competence.Competence;
import com.heroforge.competence.CompetenceCatalogue;
import com.heroforge.equipement.EquipmentFactory;
import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Personnage;
import com.heroforge.model.Race;
import com.heroforge.model.exception.NomInvalideException;

import java.util.List;

public abstract class PersonnageFactory {

    protected abstract Personnage creerPersonnage(String nom, Race race);

    public abstract ClasseRpg getClasse();

    public abstract EquipmentFactory getFabriqueEquipements();

    public final Personnage creer(String nom, Race race) {
        if (nom == null || nom.isBlank()) {
            throw new NomInvalideException("Le nom du personnage ne peut pas être vide");
        }
        if (race == null) {
            throw new IllegalArgumentException("La race est obligatoire");
        }
        return creerPersonnage(nom, race);
    }

    public final Personnage creerEquipe(String nom, Race race) {
        Personnage personnage = creer(nom, race);
        EquipmentFactory equipements = getFabriqueEquipements();
        personnage.equiper(equipements.creerArme());
        personnage.equiper(equipements.creerArmure());
        List<Competence> competences = CompetenceCatalogue.pour(getClasse());
        if (!competences.isEmpty()) {
            personnage.ajouterCompetence(competences.get(0));
        }
        return personnage;
    }
}