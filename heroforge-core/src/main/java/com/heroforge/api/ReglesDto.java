package com.heroforge.api;

/** Règles du jeu (GameConfig côté serveur). */
public record ReglesDto(int niveauMax, int statMax, int nbToursMax, int pvBase) {
}
