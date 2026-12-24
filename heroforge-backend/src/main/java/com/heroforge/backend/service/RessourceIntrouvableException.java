package com.heroforge.backend.service;

/** Levée quand un identifiant ne correspond à aucune ligne (réponse HTTP 404). */
public class RessourceIntrouvableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
