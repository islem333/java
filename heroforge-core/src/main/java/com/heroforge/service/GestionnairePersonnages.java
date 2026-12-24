package com.heroforge.service;

import com.heroforge.competence.Competence;
import com.heroforge.model.Personnage;
import com.heroforge.observer.SujetEvenements;
import com.heroforge.observer.TypeEvenement;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class GestionnairePersonnages {

    private final Map<String, Personnage> personnages = new LinkedHashMap<>();
    private final SujetEvenements sujet;

    public GestionnairePersonnages(SujetEvenements sujet) {
        this.sujet = Objects.requireNonNull(sujet, "Sujet null");
    }


    public void ajouter(Personnage personnage) {
        stocker(personnage);
        sujet.publier(TypeEvenement.PERSONNAGE_CREE, personnage.getNom() + " (" + personnage.getClasse()
                + ") a été créé avec l'identifiant " + personnage.getId());
    }

    private void stocker(Personnage personnage) {
        if (personnage == null) {
            throw new IllegalArgumentException("Le personnage ne peut pas être null");
        }
        if (personnages.containsKey(personnage.getId())) {
            throw new IllegalArgumentException("Le personnage " + personnage.getId() + " est déjà dans la collection");
        }
        personnages.put(personnage.getId(), personnage);
    }

    public Optional<Personnage> trouver(String id) {
        return Optional.ofNullable(id == null ? null : personnages.get(id.trim().toUpperCase()));
    }

    public List<Personnage> lister() {
        return List.copyOf(personnages.values());
    }


    public boolean supprimer(String id) {
        Optional<Personnage> p = trouver(id);
        if (p.isEmpty()) {
            return false;
        }
        personnages.remove(p.get().getId());
        sujet.publier(TypeEvenement.PERSONNAGE_SUPPRIME, p.get().getNom() + " a été supprimé");
        return true;
    }


    public Personnage dupliquer(String id) {
        Personnage original = trouver(id)
                .orElseThrow(() -> new IllegalArgumentException("Aucun personnage avec l'identifiant " + id));
        Personnage copie = original.copier();
        stocker(copie);
        sujet.publier(TypeEvenement.PERSONNAGE_DUPLIQUE,
                original.getNom() + " a été dupliqué : " + copie.getNom() + " [" + copie.getId() + "]");
        return copie;
    }


    public boolean gagnerNiveau(Personnage personnage) {
        Objects.requireNonNull(personnage, "Personnage null");
        boolean monte = personnage.gagnerNiveau();
        if (monte) {
            sujet.publier(TypeEvenement.MONTEE_NIVEAU,
                    personnage.getNom() + " passe au niveau " + personnage.getNiveau());
        }
        return monte;
    }

    public void attribuerCompetence(Personnage personnage, Competence competence) {
        Objects.requireNonNull(personnage, "Personnage null");
        personnage.ajouterCompetence(competence);
        sujet.publier(TypeEvenement.NOUVELLE_COMPETENCE,
                personnage.getNom() + " apprend la compétence " + competence.getNom());
    }

    public int taille() {
        return personnages.size();
    }
}
