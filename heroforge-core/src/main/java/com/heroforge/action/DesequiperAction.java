package com.heroforge.action;

import com.heroforge.equipement.Equipement;
import com.heroforge.equipement.TypeEquipement;
import com.heroforge.model.Personnage;

import java.util.Objects;

public class DesequiperAction implements ActionJoueur {

    private final Personnage personnage;
    private final TypeEquipement type;
    private Equipement retire;

    public DesequiperAction(Personnage personnage, TypeEquipement type) {
        this.personnage = Objects.requireNonNull(personnage, "Personnage null");
        this.type = Objects.requireNonNull(type, "Type null");
    }

    @Override
    public void executer() {
        retire = personnage.retirer(type).orElse(null);
    }

    @Override
    public void annuler() {
        if (retire != null) {
            personnage.equiper(retire);
        }
    }

    @Override
    public String getDescription() {
        return personnage.getNom() + " retire son équipement de type " + type;
    }
}
