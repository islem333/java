package com.heroforge.builder;

import com.heroforge.competence.Competence;
import com.heroforge.config.GameConfig;
import com.heroforge.equipement.Equipement;
import com.heroforge.factory.Fabriques;
import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Personnage;
import com.heroforge.model.Race;
import com.heroforge.model.Statistiques;
import com.heroforge.model.exception.NiveauInvalideException;
import com.heroforge.model.exception.NomInvalideException;
import com.heroforge.strategie.StrategieCombat;

import java.util.ArrayList;
import java.util.List;

public class PersonnageBuilder {

    private final ClasseRpg classe;
    private String nom;
    private Race race = Race.HUMAIN;
    private int niveau = 1;
    private Statistiques statistiques;
    private final List<Equipement> equipements = new ArrayList<>();
    private final List<Competence> competences = new ArrayList<>();
    private StrategieCombat strategie;

    public PersonnageBuilder(ClasseRpg classe) {
        if (classe == null) {
            throw new IllegalArgumentException("La classe du personnage est obligatoire");
        }
        this.classe = classe;
    }

    public PersonnageBuilder nom(String nom) {
        this.nom = nom;
        return this;
    }

    public PersonnageBuilder race(Race race) {
        if (race == null) {
            throw new IllegalArgumentException("La race ne peut pas être null");
        }
        this.race = race;
        return this;
    }

    public PersonnageBuilder niveau(int niveau) {
        this.niveau = niveau;
        return this;
    }

    public PersonnageBuilder statistiques(Statistiques statistiques) {
        this.statistiques = statistiques == null ? null : new Statistiques(statistiques);
        return this;
    }

    public PersonnageBuilder equipement(Equipement equipement) {
        if (equipement == null) {
            throw new IllegalArgumentException("L'équipement ne peut pas être null");
        }
        equipements.add(equipement);
        return this;
    }

    public PersonnageBuilder competence(Competence competence) {
        if (competence == null) {
            throw new IllegalArgumentException("La compétence ne peut pas être null");
        }
        competences.add(competence);
        return this;
    }

    public PersonnageBuilder strategie(StrategieCombat strategie) {
        if (strategie == null) {
            throw new IllegalArgumentException("La stratégie ne peut pas être null");
        }
        this.strategie = strategie;
        return this;
    }

    public Personnage build() {
        if (nom == null || nom.isBlank()) {
            throw new NomInvalideException("Le nom du personnage est obligatoire");
        }
        GameConfig config = GameConfig.getInstance();
        if (!config.estNiveauValide(niveau)) {
            throw new NiveauInvalideException(
                    "Le niveau doit être compris entre 1 et " + config.getNiveauMax() + " (reçu : " + niveau + ")");
        }

        Personnage personnage = Fabriques.pour(classe).creerEquipe(nom, race);
        personnage.definirNiveau(niveau);
        if (statistiques != null) {
            personnage.definirStatistiques(statistiques);
        }
        for (Equipement e : equipements) {
            personnage.equiper(e);
        }
        for (Competence c : competences) {
            if (!personnage.possedeCompetence(c.getNom())) {
                personnage.ajouterCompetence(c);
            }
        }
        if (strategie != null) {
            personnage.setStrategie(strategie);
        }
        return personnage;
    }
}