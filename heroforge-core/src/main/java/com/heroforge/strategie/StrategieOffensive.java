package com.heroforge.strategie;

public class StrategieOffensive implements StrategieCombat {

    @Override
    public String getNom() {
        return "Offensive";
    }

    @Override
    public int modifierAttaque(int degats) {
        return degats * 13 / 10;
    }

    @Override
    public int modifierDefense(int defense) {
        return defense * 8 / 10;
    }

    @Override
    public String toString() {
        return getNom();
    }
}
