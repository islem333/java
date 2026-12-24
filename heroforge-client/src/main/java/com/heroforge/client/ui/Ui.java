package com.heroforge.client.ui;

import com.heroforge.model.ClasseRpg;
import com.heroforge.api.PersonnageDto;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Window;

import java.util.Locale;

/** Petites fabriques de composants réutilisées par toutes les vues. */
final class Ui {

    private Ui() {
    }

    /** Classe CSS associée à une classe de personnage (couleur d'accent). */
    static String styleClasse(ClasseRpg classe) {
        return "classe-" + classe.name().toLowerCase(Locale.ROOT);
    }

    /** Médaillon rond avec l'initiale du personnage, coloré selon sa classe. */
    static StackPane avatar(PersonnageDto p, double rayon) {
        Circle cercle = new Circle(rayon);
        cercle.getStyleClass().addAll("avatar-cercle", styleClasse(p.classe()));
        Label initiale = new Label(p.nom().substring(0, 1).toUpperCase(Locale.ROOT));
        initiale.getStyleClass().add("avatar-lettre");
        initiale.setStyle("-fx-font-size: " + Math.round(rayon * 0.95) + "px;");
        StackPane pane = new StackPane(cercle, initiale);
        pane.setMinSize(rayon * 2, rayon * 2);
        pane.setMaxSize(rayon * 2, rayon * 2);
        return pane;
    }

    /** Pastille de texte (classe, type d'événement...). */
    static Label badge(String texte, String... styles) {
        Label l = new Label(texte);
        l.getStyleClass().add("badge");
        l.getStyleClass().addAll(styles);
        return l;
    }

    static Label titre(String texte) {
        Label l = new Label(texte);
        l.getStyleClass().add("section-titre");
        return l;
    }

    static Label discret(String texte) {
        Label l = new Label(texte);
        l.getStyleClass().add("texte-discret");
        l.setWrapText(true);
        return l;
    }

    static Button bouton(String texte, String... styles) {
        Button b = new Button(texte);
        b.getStyleClass().addAll(styles);
        return b;
    }

    /** Carte encadrée contenant un titre de section et des nœuds. */
    static VBox carte(String titre, Node... contenu) {
        VBox v = new VBox(10);
        v.getStyleClass().add("carte");
        if (titre != null) {
            v.getChildren().add(titre(titre));
        }
        v.getChildren().addAll(contenu);
        return v;
    }

    /** Petite tuile « valeur + libellé » (PV, Dégâts...). */
    static VBox tuile(String libelle, String valeur, String style) {
        Label v = new Label(valeur);
        v.getStyleClass().addAll("tuile-valeur", style);
        Label l = new Label(libelle.toUpperCase(Locale.ROOT));
        l.getStyleClass().add("tuile-libelle");
        VBox box = new VBox(2, v, l);
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().add("tuile");
        HBox.setHgrow(box, Priority.ALWAYS);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    static Region espace() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }

    /** Message affiché quand aucun personnage n'est sélectionné. */
    static VBox videSelection(String message) {
        Label titre = new Label("Aucun personnage sélectionné");
        titre.getStyleClass().add("vide-titre");
        Label detail = discret(message);
        VBox v = new VBox(8, titre, detail);
        v.setAlignment(Pos.CENTER);
        v.getStyleClass().add("vide");
        return v;
    }

    static void erreur(Window proprietaire, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        a.initOwner(proprietaire);
        if (proprietaire != null && proprietaire.getScene() != null) {
            a.getDialogPane().getStylesheets().addAll(proprietaire.getScene().getStylesheets());
        }
        a.setTitle("HeroForge");
        a.setHeaderText("Opération impossible");
        a.showAndWait();
    }

    static boolean confirmer(Window proprietaire, String entete, String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        a.initOwner(proprietaire);
        if (proprietaire != null && proprietaire.getScene() != null) {
            a.getDialogPane().getStylesheets().addAll(proprietaire.getScene().getStylesheets());
        }
        a.setTitle("HeroForge");
        a.setHeaderText(entete);
        return a.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }
}
