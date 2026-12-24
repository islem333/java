package com.heroforge.client.ui;

import com.heroforge.api.EvenementDto;
import com.heroforge.observer.TypeEvenement;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Locale;

/** Notifications enregistrées en base par l'observateur du serveur. */
class OngletJournal extends Onglet {

    OngletJournal(ContexteJeu ctx, Executeur executeur) {
        super("Journal", ctx, executeur);

        ListView<EvenementDto> liste = new ListView<>(ctx.getNotifications());
        liste.setPlaceholder(new Label("Aucune notification pour l'instant."));
        liste.setCellFactory(l -> new CelluleEvenement());
        VBox.setVgrow(liste, Priority.ALWAYS);
        ctx.getNotifications().addListener((ListChangeListener<EvenementDto>) c -> Platform.runLater(() -> {
            if (!liste.getItems().isEmpty()) {
                liste.scrollTo(liste.getItems().size() - 1);
            }
        }));

        Label compteur = new Label();
        compteur.getStyleClass().add("texte-discret");
        compteur.textProperty().bind(Bindings.size(ctx.getNotifications()).asString("%d notification(s)"));

        Button vider = Ui.bouton("Vider le journal", "bouton-danger");
        vider.disableProperty().bind(Bindings.isEmpty(ctx.getNotifications()));
        vider.setOnAction(e -> executeur.executer(() -> {
            ctx.viderNotifications();
            return "Journal vidé";
        }));

        HBox barre = new HBox(12, compteur, Ui.espace(), vider);
        barre.setAlignment(Pos.CENTER_LEFT);

        VBox page = new VBox(12, barre, liste);
        page.getStyleClass().add("page");
        setContent(page);
    }

    @Override
    protected void dessiner() {
        // Contenu lié à la liste observable : rien à redessiner.
    }

    private static final class CelluleEvenement extends ListCell<EvenementDto> {
        @Override
        protected void updateItem(EvenementDto e, boolean vide) {
            super.updateItem(e, vide);
            if (vide || e == null) {
                setText(null);
                setGraphic(null);
                return;
            }
            Label type = Ui.badge(libelle(e.type()), "evt-" + e.type().name().toLowerCase(Locale.ROOT).replace('_', '-'));
            type.setMinWidth(130);
            Label message = new Label(e.message());
            message.setWrapText(true);
            Label heure = new Label(heure(e.date()));
            heure.getStyleClass().add("texte-discret");
            heure.setMinWidth(60);
            HBox h = new HBox(12, heure, type, message);
            h.setAlignment(Pos.CENTER_LEFT);
            setText(null);
            setGraphic(h);
        }

        /** "2026-12-12T20:41:07.123" -> "20:41:07". */
        private static String heure(String iso) {
            if (iso == null) {
                return "";
            }
            int t = iso.indexOf('T');
            return t < 0 ? iso : iso.substring(t + 1, Math.min(iso.length(), t + 9));
        }

        private static String libelle(TypeEvenement t) {
            return switch (t) {
                case PERSONNAGE_CREE -> "Création";
                case PERSONNAGE_SUPPRIME -> "Suppression";
                case PERSONNAGE_DUPLIQUE -> "Duplication";
                case MONTEE_NIVEAU -> "Niveau";
                case NOUVELLE_COMPETENCE -> "Compétence";
                case VICTOIRE -> "Victoire";
                case DEFAITE -> "Défaite";
                case MATCH_NUL -> "Match nul";
            };
        }
    }
}
