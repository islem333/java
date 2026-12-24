package com.heroforge.action;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.Optional;

public class HistoriqueActions {

    private final Deque<ActionJoueur> pile = new ArrayDeque<>();

    public void executer(ActionJoueur action) {
        Objects.requireNonNull(action, "Action null");
        action.executer();
        pile.push(action);
    }

    public Optional<ActionJoueur> annulerDerniere() {
        ActionJoueur action = pile.poll();
        if (action != null) {
            action.annuler();
        }
        return Optional.ofNullable(action);
    }

    public int taille() {
        return pile.size();
    }
}