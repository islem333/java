package com.heroforge.observer;

import java.util.ArrayList;
import java.util.List;


public class SujetEvenements {

    private final List<ObservateurJeu> observateurs = new ArrayList<>();


    public void abonner(ObservateurJeu observateur) {
        if (observateur == null) {
            throw new IllegalArgumentException("L'observateur ne peut pas être null");
        }
        if (!observateurs.contains(observateur)) {
            observateurs.add(observateur);
        }
    }


    public void desabonner(ObservateurJeu observateur) {
        observateurs.remove(observateur);
    }

    public void publier(TypeEvenement type, String message) {
        EvenementJeu evenement = new EvenementJeu(type, message);
        for (ObservateurJeu o : List.copyOf(observateurs)) {
            o.notifier(evenement);
        }
    }

    public int nombreAbonnes() {
        return observateurs.size();
    }
}
