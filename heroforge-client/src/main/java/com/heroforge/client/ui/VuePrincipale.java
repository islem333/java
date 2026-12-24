package com.heroforge.client.ui;

import com.heroforge.api.EvenementDto;
import com.heroforge.api.PersonnageDto;
import com.heroforge.client.ApiException;

import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Fenêtre principale : barre d'outils en haut, liste des héros à gauche,
 * onglets au centre et barre d'état (avec l'état de la connexion) en bas.
 */
class VuePrincipale extends BorderPane {

    private final ContexteJeu ctx;
    private final ListView<PersonnageDto> liste = new ListView<>();
    private final Label etat = new Label("Connexion au serveur…");
    private final Label connexion = new Label();
    private final List<Onglet> onglets;
    private boolean ecouterNotifications;

    VuePrincipale(ContexteJeu ctx) {
        this.ctx = ctx;
        getStyleClass().add("racine");

        Onglet.Executeur exec = this::executer;
        onglets = List.of(
                new OngletFiche(ctx, exec),
                new OngletEquipement(ctx, exec),
                new OngletCompetences(ctx, exec),
                new OngletComparaison(ctx, exec),
                new OngletCombat(ctx, exec),
                new OngletJournal(ctx, exec),
                new OngletRegles(ctx, exec));
        TabPane tabs = new TabPane();
        tabs.getTabs().addAll(onglets);
        tabs.getStyleClass().add("onglets");

        setTop(barreOutils());
        setLeft(panneauListe());
        setCenter(tabs);
        setBottom(barreEtat());

        liste.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> afficherSelection());

        // Toute nouvelle notification reçue du serveur s'affiche aussi dans la barre d'état.
        ctx.getNotifications().addListener((ListChangeListener<EvenementDto>) c -> {
            while (c.next()) {
                if (ecouterNotifications && c.wasAdded() && !c.getAddedSubList().isEmpty()) {
                    EvenementDto e = c.getAddedSubList().get(c.getAddedSubList().size() - 1);
                    etat.setText(e.message());
                }
            }
        });

        afficherSelection();
    }

    /** Premier chargement, appelé une fois la fenêtre affichée. */
    void connecter() {
        try {
            ctx.chargerReferentiels();
            ctx.rafraichir();
            etatConnexion(true);
            etat.setText("Connecté. " + ctx.getPersonnages().size() + " héros chargé(s) depuis la base.");
            if (!ctx.getPersonnages().isEmpty()) {
                liste.getSelectionModel().selectFirst();
            }
        } catch (ApiException e) {
            etatConnexion(false);
            etat.setText(e.getMessage());
            Ui.erreur(fenetre(), e.getMessage() + "\n\nDémarrez le serveur puis cliquez sur « Actualiser ».");
        }
        afficherSelection();
        ecouterNotifications = true;
    }

    // ----- Construction -------------------------------------------------------------------

    private HBox barreOutils() {
        Label logo = new Label("HeroForge");
        logo.getStyleClass().add("logo");
        Label sous = new Label("Atelier de héros");
        sous.getStyleClass().add("logo-sous-titre");
        VBox marque = new VBox(0, logo, sous);

        Button nouveau = Ui.bouton("Nouveau héros", "bouton-accent");
        nouveau.setOnAction(e -> creer());

        Button dupliquer = Ui.bouton("Dupliquer");
        dupliquer.disableProperty().bind(liste.getSelectionModel().selectedItemProperty().isNull());
        dupliquer.setOnAction(e -> {
            PersonnageDto p = selection();
            executer(() -> {
                PersonnageDto copie = ctx.dupliquer(p);
                idASelectionner = copie.id();
                return p.nom() + " a été dupliqué";
            });
        });

        Button supprimer = Ui.bouton("Supprimer", "bouton-danger");
        supprimer.disableProperty().bind(liste.getSelectionModel().selectedItemProperty().isNull());
        supprimer.setOnAction(e -> {
            PersonnageDto p = selection();
            if (Ui.confirmer(fenetre(), "Supprimer " + p.nom() + " ?",
                    "Le personnage sera supprimé de la base de données.")) {
                executer(() -> {
                    ctx.supprimer(p);
                    return p.nom() + " a été supprimé";
                });
            }
        });

        Button demo = Ui.bouton("Charger la démo");
        demo.setOnAction(e -> executer(() -> {
            ctx.chargerDemonstration();
            return "Personnages de démonstration enregistrés";
        }));

        Button actualiser = Ui.bouton("Actualiser");
        actualiser.setOnAction(e -> executer(() -> {
            ctx.chargerReferentiels();
            return "Données rechargées depuis le serveur";
        }));

        HBox h = new HBox(10, marque, Ui.espace(), nouveau, dupliquer, supprimer, demo, actualiser);
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("barre-outils");
        return h;
    }

    private VBox panneauListe() {
        TextField recherche = new TextField();
        recherche.setPromptText("Rechercher un héros…");

        FilteredList<PersonnageDto> filtres = new FilteredList<>(ctx.getPersonnages(), p -> true);
        recherche.textProperty().addListener((o, a, texte) -> {
            String t = texte == null ? "" : texte.trim().toLowerCase(Locale.ROOT);
            filtres.setPredicate(p -> t.isEmpty()
                    || p.nom().toLowerCase(Locale.ROOT).contains(t)
                    || p.classe().toString().toLowerCase(Locale.ROOT).contains(t)
                    || p.race().toString().toLowerCase(Locale.ROOT).contains(t));
        });

        liste.setItems(filtres);
        liste.setCellFactory(l -> new CelluleHeros());
        Label vide = new Label("Aucun héros.\nCréez-en un ou chargez la démo.");
        vide.getStyleClass().add("texte-discret");
        vide.setAlignment(Pos.CENTER);
        liste.setPlaceholder(vide);
        VBox.setVgrow(liste, Priority.ALWAYS);

        Label titre = Ui.titre("Héros");
        Label compteur = new Label();
        compteur.getStyleClass().add("texte-discret");
        compteur.textProperty().bind(Bindings.size(ctx.getPersonnages()).asString("%d"));
        HBox entete = new HBox(8, titre, Ui.espace(), compteur);
        entete.setAlignment(Pos.CENTER_LEFT);

        VBox v = new VBox(10, entete, recherche, liste);
        v.getStyleClass().add("panneau-liste");
        v.setPrefWidth(290);
        return v;
    }

    private HBox barreEtat() {
        etat.getStyleClass().add("etat-texte");
        connexion.getStyleClass().add("etat-texte");
        Region pastille = new Region();
        pastille.getStyleClass().add("pastille");
        connexion.setGraphic(pastille);
        etatConnexion(false);
        connexion.setText(ctx.getAdresseServeur());
        HBox h = new HBox(12, etat, Ui.espace(), connexion);
        h.getStyleClass().add("barre-etat");
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    private void etatConnexion(boolean ok) {
        connexion.getStyleClass().removeAll("connecte", "deconnecte");
        connexion.getStyleClass().add(ok ? "connecte" : "deconnecte");
    }

    // ----- Actions ---------------------------------------------------------------------------

    /** Identifiant à sélectionner après le prochain rafraîchissement (création, duplication). */
    private Long idASelectionner;

    private void creer() {
        new DialogueCreation(fenetre(), ctx).showAndWait().ifPresent(p -> {
            idASelectionner = p.id();
            executer(() -> p.nom() + " rejoint la compagnie !");
        });
    }

    /**
     * Exécute une action (appel au serveur). Les erreurs renvoyées par le serveur
     * (nom invalide, équipement incompatible…) s'affichent dans une boîte de dialogue ;
     * dans tous les cas, les données sont rechargées depuis le serveur.
     */
    private void executer(Supplier<String> action) {
        String message = null;
        String erreur = null;
        try {
            message = action.get();
        } catch (RuntimeException ex) {
            erreur = ex.getMessage();
        }
        try {
            rafraichir();
            etatConnexion(true);
        } catch (ApiException ex) {
            etatConnexion(false);
            if (erreur == null) {
                erreur = ex.getMessage();
            }
        }
        if (erreur != null) {
            etat.setText("Erreur : " + erreur);
            Ui.erreur(fenetre(), erreur);
        } else if (message != null) {
            etat.setText(message);
        }
    }

    private void rafraichir() {
        PersonnageDto sel = selection();
        Long id = idASelectionner != null ? idASelectionner : (sel == null ? null : sel.id());
        idASelectionner = null;
        ctx.rafraichir();
        if (id != null) {
            liste.getItems().stream()
                    .filter(p -> Objects.equals(p.id(), id))
                    .findFirst()
                    .ifPresent(p -> {
                        liste.getSelectionModel().select(p);
                        liste.scrollTo(p);
                    });
        }
        liste.refresh();
        afficherSelection();
    }

    private void afficherSelection() {
        PersonnageDto p = selection();
        onglets.forEach(o -> o.afficher(p));
    }

    private PersonnageDto selection() {
        return liste.getSelectionModel().getSelectedItem();
    }

    private Window fenetre() {
        return getScene() == null ? null : getScene().getWindow();
    }

    // ----- Cellule de la liste ----------------------------------------------------------------

    private static final class CelluleHeros extends ListCell<PersonnageDto> {
        @Override
        protected void updateItem(PersonnageDto p, boolean vide) {
            super.updateItem(p, vide);
            if (vide || p == null) {
                setText(null);
                setGraphic(null);
                return;
            }
            Label nom = new Label(p.nom());
            nom.getStyleClass().add("cellule-nom");
            Label detail = new Label(p.classe() + " " + p.race() + " · niv. " + p.niveau());
            detail.getStyleClass().add("cellule-detail");
            VBox textes = new VBox(2, nom, detail);
            Label puissance = new Label(String.valueOf(p.puissance()));
            puissance.getStyleClass().add("cellule-puissance");
            HBox h = new HBox(10, Ui.avatar(p, 17), textes, Ui.espace(), puissance);
            h.setAlignment(Pos.CENTER_LEFT);
            setText(null);
            setGraphic(h);
        }
    }
}
