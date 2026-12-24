package com.heroforge.client.ui;

import com.heroforge.api.EquipementDto;
import com.heroforge.api.HistoriqueDto;
import com.heroforge.api.PersonnageDto;
import com.heroforge.equipement.EnchantementFeuDecorator;
import com.heroforge.equipement.RenforcementDecorator;
import com.heroforge.equipement.TypeEquipement;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Optional;
import java.util.function.Supplier;

/** Gestion de l'arme et de l'armure : fabrique, décorateurs et annulation (côté serveur). */
class OngletEquipement extends Onglet {

    OngletEquipement(ContexteJeu ctx, Executeur executeur) {
        super("Équipement", ctx, executeur);
    }

    @Override
    protected void dessiner() {
        PersonnageDto p = courant;
        if (p == null) {
            setContent(Ui.videSelection("Sélectionnez un héros pour gérer son équipement."));
            return;
        }

        VBox arme = emplacement(p, TypeEquipement.ARME, "Arme",
                bouton("Équiper l'arme de départ", "bouton-accent", () -> {
                    PersonnageDto r = ctx.equiperDepart(p, TypeEquipement.ARME);
                    return r.nom() + " s'équipe de " + nom(r, TypeEquipement.ARME);
                }),
                bouton("Enchanter (feu, +" + EnchantementFeuDecorator.BONUS_DEGATS + " dégâts)", "bouton-feu", () -> {
                    PersonnageDto r = ctx.ameliorer(p, TypeEquipement.ARME);
                    return "Arme enchantée : dégâts " + p.degats() + " → " + r.degats();
                }),
                bouton("Retirer", "bouton-danger", () -> {
                    ctx.retirer(p, TypeEquipement.ARME);
                    return p.nom() + " range son arme";
                }));

        VBox armure = emplacement(p, TypeEquipement.ARMURE, "Armure",
                bouton("Équiper l'armure de départ", "bouton-accent", () -> {
                    PersonnageDto r = ctx.equiperDepart(p, TypeEquipement.ARMURE);
                    return r.nom() + " revêt " + nom(r, TypeEquipement.ARMURE);
                }),
                bouton("Renforcer (+" + RenforcementDecorator.BONUS_DEFENSE + " défense)", "bouton-acier", () -> {
                    PersonnageDto r = ctx.ameliorer(p, TypeEquipement.ARMURE);
                    return "Armure renforcée : défense " + p.defense() + " → " + r.defense();
                }),
                bouton("Retirer", "bouton-danger", () -> {
                    ctx.retirer(p, TypeEquipement.ARMURE);
                    return p.nom() + " retire son armure";
                }));

        HBox emplacements = new HBox(16, arme, armure);
        HBox.setHgrow(arme, Priority.ALWAYS);
        HBox.setHgrow(armure, Priority.ALWAYS);

        HistoriqueDto h = ctx.getHistorique();
        Button annuler = Ui.bouton("Annuler la dernière action");
        annuler.setDisable(h.nombre() == 0);
        annuler.setOnAction(e -> executeur.executer(ctx::annulerDerniereAction));
        Label pile = Ui.discret(h.nombre() == 0 ? "Aucune action à annuler"
                : h.nombre() + " action(s) annulable(s) — dernière : " + h.derniere());
        HBox historique = new HBox(12, annuler, pile);
        historique.setAlignment(Pos.CENTER_LEFT);

        HBox totaux = new HBox(12,
                Ui.tuile("Dégâts totaux", String.valueOf(p.degats()), "valeur-degats"),
                Ui.tuile("Défense totale", String.valueOf(p.defense()), "valeur-defense"),
                Ui.tuile("Puissance", String.valueOf(p.puissance()), "valeur-puissance"));

        VBox page = new VBox(16,
                Ui.discret("Équipements de départ fournis par la fabrique de la classe " + p.classe()
                        + ". Les améliorations s'empilent (décorateurs) et sont enregistrées en base ; "
                        + "chaque action peut être annulée."),
                totaux, emplacements, Ui.carte("Historique (partagé par tous les clients)", historique));
        page.getStyleClass().add("page");
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        setContent(scroll);
    }

    private VBox emplacement(PersonnageDto p, TypeEquipement type, String titre, Button... boutons) {
        Optional<EquipementDto> eq = p.equipement(type);
        VBox contenu = new VBox(6);
        contenu.getStyleClass().add("emplacement");
        if (eq.isPresent()) {
            EquipementDto e = eq.get();
            Label nom = new Label(e.nom());
            nom.getStyleClass().add("emplacement-nom");
            nom.setWrapText(true);
            HBox bonus = new HBox(6);
            if (e.bonusDegats() != 0) {
                bonus.getChildren().add(Ui.badge("+" + e.bonusDegats() + " dégâts", "badge-degats"));
            }
            if (e.bonusDefense() != 0) {
                bonus.getChildren().add(Ui.badge("+" + e.bonusDefense() + " défense", "badge-defense"));
            }
            if (e.decorations() != null && !e.decorations().isEmpty()) {
                bonus.getChildren().add(Ui.badge(e.decorations().size() + " amélioration(s)", "badge-neutre"));
            }
            contenu.getChildren().addAll(nom, bonus);
        } else {
            contenu.getStyleClass().add("emplacement-vide");
            contenu.getChildren().add(Ui.discret("Emplacement vide"));
        }
        // Retirer / améliorer n'a de sens que si l'emplacement est occupé.
        boutons[1].setDisable(eq.isEmpty());
        boutons[2].setDisable(eq.isEmpty());
        VBox actions = new VBox(6, boutons);
        for (Button b : boutons) {
            b.setMaxWidth(Double.MAX_VALUE);
        }
        return Ui.carte(titre, contenu, actions);
    }

    private Button bouton(String texte, String style, Supplier<String> action) {
        Button b = Ui.bouton(texte, style);
        b.setOnAction(e -> executeur.executer(action));
        return b;
    }

    private static String nom(PersonnageDto p, TypeEquipement type) {
        return p.equipement(type).map(EquipementDto::nom).orElse("?");
    }
}
