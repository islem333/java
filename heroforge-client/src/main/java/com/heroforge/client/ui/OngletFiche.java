package com.heroforge.client.ui;

import com.heroforge.api.EquipementDto;
import com.heroforge.api.PersonnageDto;
import com.heroforge.api.StatistiquesDto;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.stream.Collectors;

/** Fiche du personnage : caractéristiques, statistiques et modifications. */
class OngletFiche extends Onglet {

    OngletFiche(ContexteJeu ctx, Executeur executeur) {
        super("Fiche", ctx, executeur);
    }

    @Override
    protected void dessiner() {
        PersonnageDto p = courant;
        if (p == null) {
            setContent(Ui.videSelection("Choisissez un héros dans la liste de gauche, créez-en un "
                    + "ou chargez les personnages de démonstration."));
            return;
        }

        VBox page = new VBox(16, entete(p), tuiles(p),
                new HBox(16, statistiques(p), resume(p)),
                new HBox(16, modifier(p), bonus()));
        for (var n : page.getChildren()) {
            if (n instanceof HBox h) {
                h.getChildren().forEach(c -> HBox.setHgrow(c, Priority.ALWAYS));
            }
        }
        page.getStyleClass().add("page");
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        setContent(scroll);
    }

    private HBox entete(PersonnageDto p) {
        Label nom = new Label(p.nom());
        nom.getStyleClass().add("hero-nom");
        Label sous = new Label(p.race() + "  ·  Niveau " + p.niveau() + " / "
                + ctx.getRegles().niveauMax() + "  ·  #" + p.id());
        sous.getStyleClass().add("hero-sous-titre");
        HBox badges = new HBox(6, Ui.badge(p.classe().toString(), Ui.styleClasse(p.classe())),
                Ui.badge("Stratégie " + p.strategie(), "badge-neutre"));
        VBox textes = new VBox(4, nom, sous, badges);
        HBox h = new HBox(18, Ui.avatar(p, 36), textes);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    private HBox tuiles(PersonnageDto p) {
        return new HBox(12,
                Ui.tuile("Points de vie", String.valueOf(p.pointsDeVie()), "valeur-pv"),
                Ui.tuile("Dégâts", String.valueOf(p.degats()), "valeur-degats"),
                Ui.tuile("Défense", String.valueOf(p.defense()), "valeur-defense"),
                Ui.tuile("Puissance", String.valueOf(p.puissance()), "valeur-puissance"));
    }

    private VBox statistiques(PersonnageDto p) {
        StatistiquesDto s = p.statistiques();
        int max = Math.max(20, Math.max(Math.max(s.force(), s.agilite()),
                Math.max(s.intelligence(), s.vitalite())));
        GridPane g = new GridPane();
        g.setHgap(12);
        g.setVgap(10);
        ligneStat(g, 0, "Force", s.force(), max, "barre-force");
        ligneStat(g, 1, "Agilité", s.agilite(), max, "barre-agilite");
        ligneStat(g, 2, "Intelligence", s.intelligence(), max, "barre-intelligence");
        ligneStat(g, 3, "Vitalité", s.vitalite(), max, "barre-vitalite");
        return Ui.carte("Statistiques", g,
                Ui.discret("Bonus racial " + p.race() + " : " + p.race().bonus()));
    }

    private static void ligneStat(GridPane g, int ligne, String libelle, int valeur, int max, String style) {
        Label l = new Label(libelle);
        l.getStyleClass().add("stat-libelle");
        ProgressBar barre = new ProgressBar((double) valeur / max);
        barre.getStyleClass().addAll("barre-stat", style);
        barre.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(barre, Priority.ALWAYS);
        Label v = new Label(String.valueOf(valeur));
        v.getStyleClass().add("stat-valeur");
        g.addRow(ligne, l, barre, v);
    }

    private VBox resume(PersonnageDto p) {
        String equip = p.equipements().isEmpty() ? "aucun"
                : p.equipements().stream().map(EquipementDto::nom).collect(Collectors.joining(", "));
        String comp = p.competences().isEmpty() ? "aucune" : String.join(", ", p.competences());
        Label e = new Label(equip);
        e.setWrapText(true);
        Label c = new Label(comp);
        c.setWrapText(true);
        return Ui.carte("Équipement et compétences",
                Ui.discret("Équipements"), e, Ui.discret("Compétences"), c);
    }

    private VBox modifier(PersonnageDto p) {
        TextField nom = new TextField(p.nom());
        nom.setPromptText("Nouveau nom");
        HBox.setHgrow(nom, Priority.ALWAYS);
        Button renommer = Ui.bouton("Renommer");
        Runnable actionRenommer = () -> executeur.executer(() -> {
            PersonnageDto r = ctx.renommer(p, nom.getText());
            return p.nom() + " s'appelle désormais " + r.nom();
        });
        renommer.setOnAction(e -> actionRenommer.run());
        nom.setOnAction(e -> actionRenommer.run());

        Button niveau = Ui.bouton("Gagner un niveau", "bouton-accent");
        niveau.setDisable(p.niveau() >= ctx.getRegles().niveauMax());
        niveau.setOnAction(e -> executeur.executer(() -> {
            PersonnageDto r = ctx.gagnerNiveau(p);
            return r.nom() + " passe au niveau " + r.niveau() + " (+1 à chaque statistique)";
        }));

        ComboBox<String> strategie = new ComboBox<>();
        strategie.getItems().setAll(ctx.getStrategies());
        strategie.setValue(p.strategie());
        Button appliquer = Ui.bouton("Appliquer");
        appliquer.setOnAction(e -> executeur.executer(() -> {
            PersonnageDto r = ctx.choisirStrategie(p, strategie.getValue());
            return r.nom() + " adopte la stratégie " + r.strategie();
        }));

        return Ui.carte("Modifier",
                new HBox(8, nom, renommer),
                new HBox(8, strategie, appliquer),
                niveau);
    }

    private VBox bonus() {
        int max = ctx.getRegles().statMax();
        Spinner<Integer> force = spinner(max);
        Spinner<Integer> agilite = spinner(max);
        Spinner<Integer> intel = spinner(max);
        Spinner<Integer> vita = spinner(max);
        FlowPane champs = new FlowPane(12, 8,
                champ("Force", force), champ("Agilité", agilite),
                champ("Intelligence", intel), champ("Vitalité", vita));
        Button ajouter = Ui.bouton("Ajouter le bonus");
        ajouter.setOnAction(e -> executeur.executer(() -> {
            PersonnageDto r = ctx.ajouterBonus(courant, new StatistiquesDto(force.getValue(), agilite.getValue(),
                    intel.getValue(), vita.getValue()));
            StatistiquesDto s = r.statistiques();
            return "Bonus appliqué à " + r.nom() + " : FOR " + s.force() + ", AGI " + s.agilite()
                    + ", INT " + s.intelligence() + ", VIT " + s.vitalite();
        }));
        return Ui.carte("Bonus de statistiques", champs, ajouter);
    }

    private static Spinner<Integer> spinner(int max) {
        Spinner<Integer> s = new Spinner<>(0, max, 0);
        s.setEditable(true);
        s.setPrefWidth(90);
        return s;
    }

    private static VBox champ(String libelle, Spinner<Integer> s) {
        return new VBox(4, Ui.discret(libelle), s);
    }
}
