package com.heroforge.backend.persistance;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Règles modifiables (une seule ligne, id = 1), rechargées dans GameConfig au démarrage. */
@Entity
@Table(name = "regles")
public class ReglesEntity {

    public static final long ID_UNIQUE = 1L;

    @Id
    private Long id = ID_UNIQUE;

    @Column(name = "niveau_max", nullable = false)
    private int niveauMax;

    @Column(name = "nb_tours_max", nullable = false)
    private int nbToursMax;

    protected ReglesEntity() {
        // requis par JPA
    }

    public ReglesEntity(int niveauMax, int nbToursMax) {
        this.niveauMax = niveauMax;
        this.nbToursMax = nbToursMax;
    }

    public Long getId() {
        return id;
    }

    public int getNiveauMax() {
        return niveauMax;
    }

    public void setNiveauMax(int niveauMax) {
        this.niveauMax = niveauMax;
    }

    public int getNbToursMax() {
        return nbToursMax;
    }

    public void setNbToursMax(int nbToursMax) {
        this.nbToursMax = nbToursMax;
    }
}
