package com.heroforge.client.ui;

import com.heroforge.api.PersonnageDto;
import com.heroforge.api.StatistiquesDto;

import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.ToIntFunction;

/** Comparaison côte à côte de deux personnages, meilleures valeurs mises en évidence. */
class OngletComparaison extends Onglet {

    private final SelecteurDuel selecteur;
    private final VBox resultat = new VBox(12);

    OngletComparaison(ContexteJeu ctx, Executeur executeur) {
        super("Comparaison", ctx, executeur);
        selecteur = new SelecteurDuel(ctx.getPersonnages());
        selecteur.premier.valueProperty().addListener((o, a, b) -> tableau());
        selecteur.second.valueProperty().addListener((o, a, b) -> tableau());

        VBox page = new VBox(16, Ui.carte("Choisir deux personnages", selecteur), resultat);
        page.getStyleClass().add("page");
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        setContent(scroll);
    }

    @Override
    protected void dessiner() {
        selecteur.proposer(courant, ctx.getPersonnages());
        tableau();
    }

    private void tableau() {
        resultat.getChildren().clear();
        PersonnageDto a = selecteur.premier.getValue();
        PersonnageDto b = selecteur.second.getValue();
        if (a == null || b == null) {
            resultat.getChildren().add(Ui.discret("Sélectionnez deux personnages pour les comparer."));
            return;
        }

        GridPane g = new GridPane();
        g.getStyleClass().add("tableau");
        ColumnConstraints c0 = new ColumnConstraints(140);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        c1.setHalignment(HPos.CENTER);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        c2.setHalignment(HPos.CENTER);
        g.getColumnConstraints().addAll(c0, c1, c2);

        int l = 0;
        g.addRow(l++, cellule("", "tableau-entete"), cellule(a.nom(), "tableau-entete"),
                cellule(b.nom(), "tableau-entete"));
        texte(g, l++, "Classe", a.classe().toString(), b.classe().toString());
        texte(g, l++, "Race", a.race().toString(), b.race().toString());
        StatistiquesDto sa = a.statistiques();
        StatistiquesDto sb = b.statistiques();
        nombre(g, l++, "Niveau", a, b, PersonnageDto::niveau);
        nombre(g, l++, "Force", sa.force(), sb.force());
        nombre(g, l++, "Agilité", sa.agilite(), sb.agilite());
        nombre(g, l++, "Intelligence", sa.intelligence(), sb.intelligence());
        nombre(g, l++, "Vitalité", sa.vitalite(), sb.vitalite());
        nombre(g, l++, "PV", a, b, PersonnageDto::pointsDeVie);
        nombre(g, l++, "Dégâts", a, b, PersonnageDto::degats);
        nombre(g, l++, "Défense", a, b, PersonnageDto::defense);
        nombre(g, l++, "Puissance", a, b, PersonnageDto::puissance);
        texte(g, l++, "Équipements", String.valueOf(a.equipements().size()),
                String.valueOf(b.equipements().size()));
        texte(g, l++, "Compétences", String.valueOf(a.competences().size()),
                String.valueOf(b.competences().size()));
        texte(g, l, "Stratégie", a.strategie(), b.strategie());

        int diff = a.puissance() - b.puissance();
        String conclusion;
        if (diff > 0) {
            conclusion = a.nom() + " est plus puissant (" + a.puissance() + " contre " + b.puissance() + ")";
        } else if (diff < 0) {
            conclusion = b.nom() + " est plus puissant (" + b.puissance() + " contre " + a.puissance() + ")";
        } else {
            conclusion = "Égalité de puissance (" + a.puissance() + ")";
        }
        Label c = new Label(conclusion);
        c.getStyleClass().add("bandeau");
        c.setMaxWidth(Double.MAX_VALUE);

        resultat.getChildren().addAll(Ui.carte("Résultat", g), c);
    }

    private static void texte(GridPane g, int ligne, String libelle, String va, String vb) {
        g.addRow(ligne, cellule(libelle, "tableau-libelle"), cellule(va, "tableau-cellule"),
                cellule(vb, "tableau-cellule"));
    }

    private static void nombre(GridPane g, int ligne, String libelle, PersonnageDto a, PersonnageDto b,
                               ToIntFunction<PersonnageDto> f) {
        nombre(g, ligne, libelle, f.applyAsInt(a), f.applyAsInt(b));
    }

    private static void nombre(GridPane g, int ligne, String libelle, int va, int vb) {
        g.addRow(ligne, cellule(libelle, "tableau-libelle"),
                cellule(String.valueOf(va), va > vb ? "tableau-meilleur" : "tableau-cellule"),
                cellule(String.valueOf(vb), vb > va ? "tableau-meilleur" : "tableau-cellule"));
    }

    private static Label cellule(String texte, String style) {
        Label l = new Label(texte);
        l.getStyleClass().add(style);
        l.setMaxWidth(Double.MAX_VALUE);
        if (!"tableau-libelle".equals(style)) {
            l.setAlignment(Pos.CENTER);
        }
        GridPane.setHgrow(l, Priority.ALWAYS);
        return l;
    }
}
