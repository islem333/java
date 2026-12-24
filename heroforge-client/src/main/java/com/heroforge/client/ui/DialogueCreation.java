package com.heroforge.client.ui;

import com.heroforge.model.ClasseRpg;
import com.heroforge.api.PersonnageDto;
import com.heroforge.model.Race;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Formulaire de création d'un personnage (envoyé au serveur : POST /api/personnages).
 * Les erreurs de validation sont affichées dans le formulaire sans le fermer.
 */
class DialogueCreation extends Dialog<PersonnageDto> {

    private PersonnageDto cree;

    DialogueCreation(Window proprietaire, ContexteJeu ctx) {
        initOwner(proprietaire);
        setTitle("Nouveau personnage");
        setHeaderText("Forger un nouveau héros");

        ButtonType creer = new ButtonType("Créer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(creer, ButtonType.CANCEL);
        getDialogPane().getStylesheets().addAll(proprietaire.getScene().getStylesheets());
        getDialogPane().getStyleClass().add("dialogue");

        TextField nom = new TextField();
        nom.setPromptText("Ex. Aragorn");

        ComboBox<ClasseRpg> classe = new ComboBox<>();
        classe.getItems().setAll(ClasseRpg.values());
        classe.setValue(ClasseRpg.GUERRIER);

        ComboBox<Race> race = new ComboBox<>();
        race.getItems().setAll(Race.values());
        race.setValue(Race.HUMAIN);

        Spinner<Integer> niveau = new Spinner<>(1, ctx.getRegles().niveauMax(), 1);
        niveau.setEditable(true);

        ComboBox<String> strategie = new ComboBox<>();
        strategie.getItems().setAll(ctx.getStrategies());
        if (!strategie.getItems().isEmpty()) {
            strategie.setValue(strategie.getItems().get(0));
        }

        Label bonus = Ui.discret("");
        Runnable majBonus = () -> bonus.setText("Bonus racial : " + race.getValue().bonus());
        race.valueProperty().addListener((o, a, b) -> majBonus.run());
        majBonus.run();

        Label erreur = new Label();
        erreur.getStyleClass().add("erreur");
        erreur.setWrapText(true);
        erreur.managedProperty().bind(erreur.visibleProperty());
        erreur.setVisible(false);

        GridPane g = new GridPane();
        g.setHgap(12);
        g.setVgap(10);
        g.addRow(0, new Label("Nom"), nom);
        g.addRow(1, new Label("Classe"), classe);
        g.addRow(2, new Label("Race"), race);
        g.addRow(3, new Label(""), bonus);
        g.addRow(4, new Label("Niveau"), niveau);
        g.addRow(5, new Label("Stratégie"), strategie);
        for (Node n : new Node[]{nom, classe, race, niveau, strategie}) {
            ((javafx.scene.control.Control) n).setPrefWidth(260);
        }

        VBox contenu = new VBox(12, g, erreur);
        getDialogPane().setContent(contenu);

        // On tente la création au clic sur « Créer » ; en cas d'erreur, le dialogue reste ouvert.
        Node boutonCreer = getDialogPane().lookupButton(creer);
        boutonCreer.addEventFilter(ActionEvent.ACTION, e -> {
            try {
                niveau.commitValue(); // valide la saisie clavier éventuelle du spinner
                cree = ctx.creer(classe.getValue(), nom.getText(), race.getValue(),
                        niveau.getValue(), strategie.getValue());
            } catch (RuntimeException ex) {
                erreur.setText(ex.getMessage());
                erreur.setVisible(true);
                getDialogPane().getScene().getWindow().sizeToScene();
                e.consume();
            }
        });

        setResultConverter(b -> b == creer ? cree : null);
        Platform.runLater(nom::requestFocus);
    }
}
