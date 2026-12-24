package com.heroforge.backend.persistance;

import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Race;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Ligne de la table {@code personnage}. Les quatre sous-classes du modèle (Guerrier, Mage...)
 * sont stockées dans une seule table, distinguées par la colonne {@code classe} ;
 * la fabrique correspondante recrée le bon objet au chargement.
 */
@Entity
@Table(name = "personnage")
public class PersonnageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClasseRpg classe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Race race;

    @Column(nullable = false)
    private int niveau;

    // "force" est un mot réservé en MySQL : on préfixe les colonnes de statistiques.
    @Column(name = "stat_force", nullable = false)
    private int force;

    @Column(name = "stat_agilite", nullable = false)
    private int agilite;

    @Column(name = "stat_intelligence", nullable = false)
    private int intelligence;

    @Column(name = "stat_vitalite", nullable = false)
    private int vitalite;

    @Column(nullable = false, length = 30)
    private String strategie;

    @ElementCollection
    @CollectionTable(name = "personnage_equipement", joinColumns = @JoinColumn(name = "personnage_id"))
    @OrderColumn(name = "ordre")
    private List<EquipementPorte> equipements = new ArrayList<>();

    /** Noms des compétences, dans l'ordre d'apprentissage (la 1re sert en combat). */
    @ElementCollection
    @CollectionTable(name = "personnage_competence", joinColumns = @JoinColumn(name = "personnage_id"))
    @Column(name = "nom_competence", nullable = false, length = 60)
    @OrderColumn(name = "ordre")
    private List<String> competences = new ArrayList<>();

    protected PersonnageEntity() {
        // requis par JPA
    }

    public PersonnageEntity(ClasseRpg classe, Race race) {
        this.classe = classe;
        this.race = race;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public ClasseRpg getClasse() {
        return classe;
    }

    public Race getRace() {
        return race;
    }

    public int getNiveau() {
        return niveau;
    }

    public void setNiveau(int niveau) {
        this.niveau = niveau;
    }

    public int getForce() {
        return force;
    }

    public int getAgilite() {
        return agilite;
    }

    public int getIntelligence() {
        return intelligence;
    }

    public int getVitalite() {
        return vitalite;
    }

    public void setStatistiques(int force, int agilite, int intelligence, int vitalite) {
        this.force = force;
        this.agilite = agilite;
        this.intelligence = intelligence;
        this.vitalite = vitalite;
    }

    public String getStrategie() {
        return strategie;
    }

    public void setStrategie(String strategie) {
        this.strategie = strategie;
    }

    public List<EquipementPorte> getEquipements() {
        return equipements;
    }

    public List<String> getCompetences() {
        return competences;
    }
}
