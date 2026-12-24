package com.heroforge.strategie;

public interface StrategieCombat {

    String getNom();

    int modifierAttaque(int degats);

    int modifierDefense(int defense);
}