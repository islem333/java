package com.heroforge.strategie;

public class StrategieEquilibree implements StrategieCombat {

    @Override
    public String getNom() {
        return "Équilibrée";
    }

    @Override
    public int modifierAttaque(int degats) {
        return degats;
    }

    @Override
    public int modifierDefense(int defense) {
        return defense;
    }

    @Override
    public String toString() {
        return getNom();
    }
}
