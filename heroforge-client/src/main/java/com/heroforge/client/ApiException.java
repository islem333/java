package com.heroforge.client;

/** Erreur renvoyée par le serveur (message métier) ou problème de connexion. */
public class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int statut;

    public ApiException(int statut, String message) {
        super(message);
        this.statut = statut;
    }

    /** Code HTTP, ou 0 si le serveur est injoignable. */
    public int getStatut() {
        return statut;
    }
}
