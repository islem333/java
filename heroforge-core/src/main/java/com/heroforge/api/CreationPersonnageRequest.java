package com.heroforge.api;

import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Race;

/** Corps de {@code POST /api/personnages}. */
public record CreationPersonnageRequest(String nom, ClasseRpg classe, Race race, int niveau, String strategie) {
}
