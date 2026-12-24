package com.heroforge.observer;

import java.util.Objects;

public record EvenementJeu(TypeEvenement type, String message) {

    public EvenementJeu {
        Objects.requireNonNull(type, "Type d'événement null");
        message = message == null ? "" : message;
    }

    @Override
    public String toString() {
        return "[" + type + "] " + message;
    }
}
