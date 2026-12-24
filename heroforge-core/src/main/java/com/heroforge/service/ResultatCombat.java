package com.heroforge.service;

import com.heroforge.model.Personnage;

import java.util.List;
public record ResultatCombat(Personnage gagnant, Personnage perdant, int tours, boolean egalite,
                             List<String> journal) {

    public ResultatCombat {
        journal = List.copyOf(journal);
    }
}
