package com.heroforge.strategie;

public class StrategieDefensive implements StrategieCombat {

    @Override
    public String getNom() {
        return "Défensive";
    }

    @Override
    public int modifierAttaque(int degats) {
        return degats * 8 / 10;
    }

    @Override
    public int modifierDefense(int defense) {
        return defense * 13 / 10;
    }

    @Override
    public String toString() {
        return getNom();
    }
}
