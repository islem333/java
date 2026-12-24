package com.heroforge.client;

import com.heroforge.client.ui.HeroForgeApp;

/**
 * Lanceur du client (à exécuter depuis l'IDE ou le JAR).
 * Adresse du serveur : {@code -Dheroforge.api=http://hote:8080/api}
 * ou variable d'environnement {@code HEROFORGE_API} (défaut : http://localhost:8080/api).
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        javafx.application.Application.launch(HeroForgeApp.class, args);
    }
}
