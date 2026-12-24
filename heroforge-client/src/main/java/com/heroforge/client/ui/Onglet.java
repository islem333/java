package com.heroforge.client.ui;

import com.heroforge.api.PersonnageDto;

import javafx.scene.control.Tab;

import java.util.function.Supplier;

/**
 * Onglet de la fenêtre principale. Chaque onglet sait s'afficher pour le personnage
 * sélectionné et passe par un {@link Executeur} pour lancer les actions métier.
 */
abstract class Onglet extends Tab {

    /** Exécute une action, rafraîchit l'interface et affiche le message renvoyé (ou l'erreur). */
    @FunctionalInterface
    interface Executeur {
        void executer(Supplier<String> action);
    }

    protected final ContexteJeu ctx;
    protected final Executeur executeur;
    protected PersonnageDto courant;

    protected Onglet(String titre, ContexteJeu ctx, Executeur executeur) {
        super(titre);
        this.ctx = ctx;
        this.executeur = executeur;
        setClosable(false);
    }

    /** Met à jour le contenu de l'onglet ; {@code p} peut être {@code null}. */
    final void afficher(PersonnageDto p) {
        this.courant = p;
        dessiner();
    }

    protected abstract void dessiner();
}
