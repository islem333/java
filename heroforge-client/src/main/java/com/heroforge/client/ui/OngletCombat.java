package com.heroforge.client.ui;

import com.heroforge.api.CombatDto;
import com.heroforge.api.PersonnageDto;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Simulation de combat avec rejouage animé du journal et barres de vie. */
class OngletCombat extends Onglet {

    private static final Pattern DEGATS = Pattern.compile("inflige \\d+ dégâts à (.+) \\((\\d+) PV restants\\)$");
    private static final double DELAI_MS = 140;

    private final SelecteurDuel selecteur;
    private final Button combattre = Ui.bouton("Lancer le combat", "bouton-accent", "bouton-grand");
    private final CheckBox anime = new CheckBox("Animation");
    private final Jauge jaugeA = new Jauge();
    private final Jauge jaugeB = new Jauge();
    private final Label bandeau = new Label();
    private final ListView<String> journal = new ListView<>();
    private Timeline timeline;

    OngletCombat(ContexteJeu ctx, Executeur executeur) {
        super("Combat", ctx, executeur);
        selecteur = new SelecteurDuel(ctx.getPersonnages());
        anime.setSelected(true);
        combattre.setOnAction(e -> lancer());

        HBox commandes = new HBox(16, selecteur, Ui.espace(), anime, combattre);
        commandes.setAlignment(Pos.CENTER_LEFT);

        HBox jauges = new HBox(16, jaugeA, jaugeB);
        HBox.setHgrow(jaugeA, Priority.ALWAYS);
        HBox.setHgrow(jaugeB, Priority.ALWAYS);

        bandeau.getStyleClass().add("bandeau");
        bandeau.setMaxWidth(Double.MAX_VALUE);
        bandeau.setVisible(false);
        bandeau.managedProperty().bind(bandeau.visibleProperty());

        journal.setPlaceholder(new Label("Le déroulé du combat s'affichera ici."));
        journal.setCellFactory(l -> new CelluleJournal());
        journal.getStyleClass().add("journal-combat");
        VBox.setVgrow(journal, Priority.ALWAYS);

        VBox page = new VBox(16, Ui.carte("Combattants", commandes), jauges, bandeau, journal);
        page.getStyleClass().add("page");
        setContent(page);
    }

    @Override
    protected void dessiner() {
        selecteur.proposer(courant, ctx.getPersonnages());
    }

    private void lancer() {
        PersonnageDto a = selecteur.premier.getValue();
        PersonnageDto b = selecteur.second.getValue();
        if (timeline != null) {
            timeline.stop();
        }
        executeur.executer(() -> {
            if (a == null || b == null) {
                throw new IllegalStateException("choisissez deux combattants.");
            }
            CombatDto r = ctx.combattre(a, b);
            rejouer(r);
            return "Combat : " + r.nomPremier() + " contre " + r.nomSecond();
        });
    }

    private void rejouer(CombatDto r) {
        String nomA = r.nomPremier();
        String nomB = r.nomSecond();
        int pvA = r.pvPremier();
        int pvB = r.pvSecond();
        jaugeA.initialiser(nomA, pvA);
        jaugeB.initialiser(nomB, pvB);
        journal.getItems().clear();
        bandeau.setVisible(false);
        String conclusion = r.egalite()
                ? "Match nul après " + r.tours() + " tours"
                : r.gagnant() + " remporte le combat en " + r.tours() + " tours !";
        List<String> lignes = r.journal();

        if (!anime.isSelected()) {
            lignes.forEach(l -> appliquer(l, nomA, nomB));
            terminer(conclusion);
            return;
        }
        combattre.setDisable(true);
        timeline = new Timeline();
        for (int i = 0; i < lignes.size(); i++) {
            String ligne = lignes.get(i);
            timeline.getKeyFrames().add(new KeyFrame(Duration.millis(i * DELAI_MS),
                    e -> appliquer(ligne, nomA, nomB)));
        }
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(lignes.size() * DELAI_MS),
                e -> terminer(conclusion)));
        timeline.play();
    }

    private void appliquer(String ligne, String nomA, String nomB) {
        journal.getItems().add(ligne);
        journal.scrollTo(journal.getItems().size() - 1);
        Matcher m = DEGATS.matcher(ligne);
        if (m.find() && !nomA.equals(nomB)) {
            String cible = m.group(1);
            int pv = Integer.parseInt(m.group(2));
            if (cible.equals(nomA)) {
                jaugeA.maj(pv);
            } else if (cible.equals(nomB)) {
                jaugeB.maj(pv);
            }
        }
    }

    private void terminer(String conclusion) {
        bandeau.setText(conclusion);
        bandeau.setVisible(true);
        combattre.setDisable(false);
    }

    /** Barre de points de vie d'un combattant. */
    private static final class Jauge extends VBox {
        private final Label nom = new Label("—");
        private final Label valeur = new Label("");
        private final ProgressBar barre = new ProgressBar(1);
        private int max = 1;

        Jauge() {
            super(6);
            getStyleClass().addAll("carte", "jauge");
            nom.getStyleClass().add("jauge-nom");
            valeur.getStyleClass().add("texte-discret");
            barre.setMaxWidth(Double.MAX_VALUE);
            barre.getStyleClass().add("barre-pv");
            HBox haut = new HBox(nom, Ui.espace(), valeur);
            getChildren().addAll(haut, barre);
        }

        void initialiser(String n, int pvMax) {
            nom.setText(n);
            max = Math.max(1, pvMax);
            maj(pvMax);
        }

        void maj(int pv) {
            double ratio = Math.max(0, (double) pv / max);
            barre.setProgress(ratio);
            valeur.setText(Math.max(0, pv) + " / " + max + " PV");
            barre.getStyleClass().removeAll("pv-moyen", "pv-bas");
            if (ratio < 0.25) {
                barre.getStyleClass().add("pv-bas");
            } else if (ratio < 0.5) {
                barre.getStyleClass().add("pv-moyen");
            }
        }
    }

    private static final class CelluleJournal extends ListCell<String> {
        @Override
        protected void updateItem(String l, boolean vide) {
            super.updateItem(l, vide);
            getStyleClass().removeAll("ligne-fin", "ligne-info");
            setText(vide ? null : l);
            if (!vide && l != null) {
                if (l.contains("remporte") || l.contains("Match nul")) {
                    getStyleClass().add("ligne-fin");
                } else if (!l.startsWith("Tour")) {
                    getStyleClass().add("ligne-info");
                }
            }
        }
    }
}
