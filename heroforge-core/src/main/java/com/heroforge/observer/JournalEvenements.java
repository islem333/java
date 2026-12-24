package com.heroforge.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JournalEvenements implements ObservateurJeu {

    private final List<EvenementJeu> evenements = new ArrayList<>();

    @Override
    public void notifier(EvenementJeu evenement) {
        evenements.add(evenement);
    }

    public List<EvenementJeu> getEvenements() {
        return Collections.unmodifiableList(evenements);
    }


    public boolean contient(TypeEvenement type) {
        return evenements.stream().anyMatch(e -> e.type() == type);
    }

    public void vider() {
        evenements.clear();
    }
}
