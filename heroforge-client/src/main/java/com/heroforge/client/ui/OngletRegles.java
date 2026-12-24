package com.heroforge.client.ui;

import com.heroforge.api.ReglesDto;
import com.heroforge.model.Race;
import com.heroforge.model.Statistiques;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Règles du jeu (GameConfig du serveur, sauvegardé en base) et bonus raciaux. */
class OngletRegles extends Onglet {

    OngletRegles(ContexteJeu ctx, Executeur executeur) {
        super("Règles", ctx, executeur);
    }

    @Override
    protected void dessiner() {
        ReglesDto cfg = ctx.getRegles();

        GridPane valeurs = new GridPane();
        valeurs.setHgap(24);
        valeurs.setVgap(8);
        valeurs.addRow(0, Ui.discret("Niveau maximum"), new Label(String.valueOf(cfg.niveauMax())));
        valeurs.addRow(1, Ui.discret("Statistique maximale"), new Label(String.valueOf(cfg.statMax())));
        valeurs.addRow(2, Ui.discret("Tours maximum par combat"), new Label(String.valueOf(cfg.nbToursMax())));
        valeurs.addRow(3, Ui.discret("Points de vie de base"), new Label(String.valueOf(cfg.pvBase())));

        Spinner<Integer> niveauMax = new Spinner<>(1, 999, cfg.niveauMax());
        Spinner<Integer> toursMax = new Spinner<>(1, 500, cfg.nbToursMax());
        niveauMax.setEditable(true);
        toursMax.setEditable(true);
        Button appliquer = Ui.bouton("Appliquer", "bouton-accent");
        appliquer.setOnAction(e -> executeur.executer(() -> {
            ReglesDto r = ctx.modifierRegles(niveauMax.getValue(), toursMax.getValue());
            return "Règles enregistrées : niveau max " + r.niveauMax() + ", " + r.nbToursMax() + " tours max";
        }));
        Button defaut = Ui.bouton("Valeurs par défaut");
        defaut.setOnAction(e -> executeur.executer(() -> {
            ctx.reinitialiserRegles();
            return "Règles réinitialisées";
        }));
        HBox reglage = new HBox(12, new VBox(4, Ui.discret("Niveau max"), niveauMax),
                new VBox(4, Ui.discret("Tours max"), toursMax), appliquer, defaut);
        reglage.setAlignment(Pos.BOTTOM_LEFT);

        VBox formules = new VBox(6,
                formule("PV", "PV de base + vitalité × 10 + niveau × 5"),
                formule("Dégâts", "attribut principal + niveau + bonus des équipements"),
                formule("Défense", "vitalité / 2 + bonus des équipements"),
                formule("Puissance", "PV / 10 + dégâts × 2 + défense"));

        GridPane races = new GridPane();
        races.getStyleClass().add("tableau");
        String[] entetes = {"Race", "Force", "Agilité", "Intelligence", "Vitalité"};
        for (int i = 0; i < entetes.length; i++) {
            Label l = new Label(entetes[i]);
            l.getStyleClass().add("tableau-entete");
            l.setMaxWidth(Double.MAX_VALUE);
            races.add(l, i, 0);
        }
        int ligne = 1;
        for (Race r : Race.values()) {
            Statistiques b = r.bonus();
            races.addRow(ligne++, cell(r.toString()), cell("+" + b.getForce()), cell("+" + b.getAgilite()),
                    cell("+" + b.getIntelligence()), cell("+" + b.getVitalite()));
        }

        VBox gauche = new VBox(16, Ui.carte("Paramètres actuels", valeurs), Ui.carte("Modifier les règles", reglage));
        VBox droite = new VBox(16, Ui.carte("Formules", formules), Ui.carte("Bonus raciaux", races));
        HBox.setHgrow(gauche, Priority.ALWAYS);
        HBox.setHgrow(droite, Priority.ALWAYS);
        HBox page = new HBox(16, gauche, droite);
        page.getStyleClass().add("page");
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        setContent(scroll);
    }

    private static HBox formule(String nom, String expr) {
        Label n = new Label(nom);
        n.getStyleClass().add("formule-nom");
        n.setMinWidth(90);
        Label e = new Label("= " + expr);
        e.setWrapText(true);
        return new HBox(8, n, e);
    }

    private static Label cell(String t) {
        Label l = new Label(t);
        l.getStyleClass().add("tableau-cellule");
        l.setMaxWidth(Double.MAX_VALUE);
        return l;
    }
}
