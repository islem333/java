package com.heroforge.action;

import com.heroforge.equipement.Equipement;
import com.heroforge.model.Personnage;

import java.util.Objects;

public class EquiperAction implements ActionJoueur {

    private final Personnage personnage;
    private final Equipement equipement;
    private Equipement precedent;

    public EquiperAction(Personnage personnage, Equipement equipement) {
        this.personnage = Objects.requireNonNull(personnage, "Personnage null");
        this.equipement = Objects.requireNonNull(equipement, "Équipement null");
    }

    @Override
    public void executer() {
        precedent = personnage.equiper(equipement).orElse(null);
    }

    /** Remet l'ancien équipement, ou libère l'emplacement s'il n'y en avait pas. */
    @Override
    public void annuler() {
        if (precedent != null) {
            personnage.equiper(precedent);
        } else {
            personnage.retirer(equipement.getType());
        }
    }

    @Override
    public String getDescription() {
        return personnage.getNom() + " équipe " + equipement.getNom();
    }
}
