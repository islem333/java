package com.heroforge.client.ui;

import com.heroforge.api.PersonnageDto;

import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;

/** Deux listes déroulantes pour choisir deux personnages (comparaison, combat). */
class SelecteurDuel extends HBox {

    final ComboBox<PersonnageDto> premier = combo("Premier personnage");
    final ComboBox<PersonnageDto> second = combo("Second personnage");

    SelecteurDuel(ObservableList<PersonnageDto> personnages) {
        super(12);
        premier.setItems(personnages);
        second.setItems(personnages);
        Label vs = new Label("VS");
        vs.getStyleClass().add("vs");
        getChildren().addAll(premier, vs, second);
        setAlignment(Pos.CENTER_LEFT);

        // Après une suppression ou un rafraîchissement, on retrouve chaque personnage par son id.
        personnages.addListener((ListChangeListener<PersonnageDto>) c -> Platform.runLater(() -> {
            resynchroniser(premier, personnages);
            resynchroniser(second, personnages);
        }));
    }

    /** Pré-remplit les cases vides avec le personnage sélectionné, puis un adversaire. */
    void proposer(PersonnageDto courant, ObservableList<PersonnageDto> personnages) {
        if (premier.getValue() == null && courant != null) {
            premier.setValue(courant);
        }
        if (second.getValue() == null) {
            personnages.stream().filter(p -> premier.getValue() == null || !p.id().equals(premier.getValue().id())).findFirst().ifPresent(second::setValue);
        }
    }

    private static void resynchroniser(ComboBox<PersonnageDto> combo, ObservableList<PersonnageDto> liste) {
        PersonnageDto v = combo.getValue();
        if (v == null) {
            return;
        }
        PersonnageDto nouveau = liste.stream().filter(p -> p.id().equals(v.id())).findFirst().orElse(null);
        if (nouveau != v) {
            combo.setValue(nouveau);
        }
    }

    private static ComboBox<PersonnageDto> combo(String invite) {
        ComboBox<PersonnageDto> c = new ComboBox<>();
        c.setPromptText(invite);
        c.setPrefWidth(260);
        c.setCellFactory(l -> new CelluleNom());
        c.setButtonCell(new CelluleNom());
        return c;
    }

    private static final class CelluleNom extends ListCell<PersonnageDto> {
        @Override
        protected void updateItem(PersonnageDto p, boolean vide) {
            super.updateItem(p, vide);
            setText(vide || p == null ? null
                    : p.nom() + "  (" + p.classe() + ", niv. " + p.niveau() + ")");
        }
    }
}
