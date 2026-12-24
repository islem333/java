package com.heroforge.client.ui;

import com.heroforge.api.CompetenceDto;
import com.heroforge.api.PersonnageDto;
import com.heroforge.client.ApiException;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** Compétences apprises et catalogue de la classe (fourni par le serveur). */
class OngletCompetences extends Onglet {

    OngletCompetences(ContexteJeu ctx, Executeur executeur) {
        super("Compétences", ctx, executeur);
    }

    @Override
    protected void dessiner() {
        PersonnageDto p = courant;
        if (p == null) {
            setContent(Ui.videSelection("Sélectionnez un héros pour gérer ses compétences."));
            return;
        }
        List<CompetenceDto> disponibles;
        try {
            disponibles = ctx.catalogue(p.classe());
        } catch (ApiException e) {
            setContent(Ui.videSelection(e.getMessage()));
            return;
        }

        ListView<String> apprises = new ListView<>();
        apprises.getItems().setAll(p.competences());
        apprises.setPlaceholder(new Label("Aucune compétence apprise"));
        VBox.setVgrow(apprises, Priority.ALWAYS);

        Button oublier = Ui.bouton("Oublier", "bouton-danger");
        oublier.disableProperty().bind(apprises.getSelectionModel().selectedItemProperty().isNull());
        oublier.setOnAction(e -> {
            String c = apprises.getSelectionModel().getSelectedItem();
            executeur.executer(() -> {
                ctx.oublier(p, c);
                return p.nom() + " oublie " + c;
            });
        });

        ListView<CompetenceDto> catalogue = new ListView<>();
        catalogue.getItems().setAll(disponibles);
        catalogue.setCellFactory(l -> new CelluleCompetence(p));
        VBox.setVgrow(catalogue, Priority.ALWAYS);

        Button apprendre = Ui.bouton("Apprendre", "bouton-accent");
        apprendre.disableProperty().bind(catalogue.getSelectionModel().selectedItemProperty().isNull());
        apprendre.setOnAction(e -> {
            CompetenceDto c = catalogue.getSelectionModel().getSelectedItem();
            executeur.executer(() -> {
                ctx.apprendre(p, c.nom());
                return p.nom() + " apprend " + c.nom();
            });
        });
        catalogue.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && catalogue.getSelectionModel().getSelectedItem() != null) {
                apprendre.fire();
            }
        });

        VBox gauche = Ui.carte("Compétences de " + p.nom(), apprises, oublier);
        VBox droite = Ui.carte("Catalogue " + p.classe(), catalogue, apprendre,
                Ui.discret("Double-cliquez pour apprendre. En combat, la première compétence "
                        + "est utilisée tous les 3 tours."));
        HBox.setHgrow(gauche, Priority.ALWAYS);
        HBox.setHgrow(droite, Priority.ALWAYS);
        gauche.setPrefWidth(400);
        droite.setPrefWidth(400);

        HBox page = new HBox(16, gauche, droite);
        page.getStyleClass().add("page");
        setContent(page);
    }

    private static final class CelluleCompetence extends ListCell<CompetenceDto> {
        private final PersonnageDto p;

        CelluleCompetence(PersonnageDto p) {
            this.p = p;
        }

        @Override
        protected void updateItem(CompetenceDto c, boolean vide) {
            super.updateItem(c, vide);
            getStyleClass().remove("deja-apprise");
            if (vide || c == null) {
                setText(null);
                setGraphic(null);
                return;
            }
            setText(c.description());
            if (p.possede(c.nom())) {
                setGraphic(Ui.badge("apprise", "badge-neutre"));
                getStyleClass().add("deja-apprise");
            } else {
                setGraphic(null);
            }
        }
    }
}
