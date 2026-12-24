package com.heroforge.ui;

import com.heroforge.action.DesequiperAction;
import com.heroforge.action.EquiperAction;
import com.heroforge.action.HistoriqueActions;
import com.heroforge.builder.PersonnageBuilder;
import com.heroforge.competence.Competence;
import com.heroforge.competence.CompetenceCatalogue;
import com.heroforge.config.GameConfig;
import com.heroforge.equipement.EnchantementFeuDecorator;
import com.heroforge.equipement.Equipement;
import com.heroforge.equipement.EquipmentFactory;
import com.heroforge.equipement.RenforcementDecorator;
import com.heroforge.equipement.TypeEquipement;
import com.heroforge.factory.Fabriques;
import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Personnage;
import com.heroforge.model.Race;
import com.heroforge.model.Statistiques;
import com.heroforge.observer.EvenementJeu;
import com.heroforge.observer.JournalEvenements;
import com.heroforge.observer.NotificationConsole;
import com.heroforge.observer.SujetEvenements;
import com.heroforge.service.ComparateurPersonnages;
import com.heroforge.service.GestionnairePersonnages;
import com.heroforge.service.ResultatCombat;
import com.heroforge.service.SimulateurCombat;
import com.heroforge.strategie.StrategieCombat;
import com.heroforge.strategie.StrategieDefensive;
import com.heroforge.strategie.StrategieEquilibree;
import com.heroforge.strategie.StrategieOffensive;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class Application {

    private static final List<StrategieCombat> STRATEGIES =
            List.of(new StrategieEquilibree(), new StrategieOffensive(), new StrategieDefensive());

    private final Scanner scanner;
    private final PrintStream out;
    private final JournalEvenements journal = new JournalEvenements();
    private final GestionnairePersonnages gestionnaire;
    private final ComparateurPersonnages comparateur = new ComparateurPersonnages();
    private final SimulateurCombat simulateur;
    private final HistoriqueActions historique = new HistoriqueActions();

    public Application(InputStream entree, PrintStream sortie) {
        this.scanner = new Scanner(Objects.requireNonNull(entree, "Entrée null"), StandardCharsets.UTF_8);
        this.out = Objects.requireNonNull(sortie, "Sortie null");
        SujetEvenements sujet = new SujetEvenements();
        sujet.abonner(new NotificationConsole(sortie));
        sujet.abonner(journal);
        this.gestionnaire = new GestionnairePersonnages(sujet);
        this.simulateur = new SimulateurCombat(sujet);
    }

    public GestionnairePersonnages getGestionnaire() {
        return gestionnaire;
    }

    public JournalEvenements getJournal() {
        return journal;
    }

    public void demarrer() {
        out.println("Bienvenue dans HeroForge !");
        boolean continuer = true;
        while (continuer) {
            afficherMenu();
            try {
                continuer = executer(lireEntier("Votre choix : ", 0, 15));
            } catch (FinEntreeException e) {
                continuer = false;
            } catch (SaisieInvalideException e) {
                out.println("Saisie invalide : " + e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                out.println("Opération impossible : " + e.getMessage());
            }
        }
        out.println("Au revoir !");
    }

    private void afficherMenu() {
        out.println();
        out.println("=== HEROFORGE ===");
        out.println(" 1. Créer un personnage           9. Dupliquer un personnage");
        out.println(" 2. Lister les personnages       10. Supprimer un personnage");
        out.println(" 3. Voir les détails             11. Comparer deux personnages");
        out.println(" 4. Modifier un personnage       12. Simuler un combat");
        out.println(" 5. Gérer les équipements        13. Règles du jeu");
        out.println(" 6. Gérer les compétences        14. Notifications");
        out.println(" 7. Bonus et enchantements       15. Charger des personnages de démonstration");
        out.println(" 8. Choisir la stratégie          0. Quitter");
    }

    private boolean executer(int choix) {
        switch (choix) {
            case 1 -> creerPersonnage();
            case 2 -> listerPersonnages();
            case 3 -> voirDetails();
            case 4 -> modifierPersonnage();
            case 5 -> gererEquipements();
            case 6 -> gererCompetences();
            case 7 -> bonusEtEnchantements();
            case 8 -> choisirStrategie();
            case 9 -> dupliquerPersonnage();
            case 10 -> supprimerPersonnage();
            case 11 -> comparerPersonnages();
            case 12 -> simulerCombat();
            case 13 -> afficherRegles();
            case 14 -> afficherNotifications();
            case 15 -> chargerDemonstration();
            default -> {
                return false;
            }
        }
        return true;
    }

    void creerPersonnage() {
        ClasseRpg classe = choisirDans("Classe :", Arrays.asList(ClasseRpg.values()));
        String nom = lireTexte("Nom : ");
        Race race = choisirDans("Race :", Arrays.asList(Race.values()));
        int niveau = lireEntier("Niveau (1-" + GameConfig.getInstance().getNiveauMax() + ") : ",
                1, GameConfig.getInstance().getNiveauMax());
        Personnage p = new PersonnageBuilder(classe).nom(nom).race(race).niveau(niveau).build();
        gestionnaire.ajouter(p);
        out.println(p.description());
    }

    void listerPersonnages() {
        if (gestionnaire.taille() == 0) {
            out.println("Aucun personnage. Créez-en un (1) ou chargez la démonstration (15).");
            return;
        }
        gestionnaire.lister().forEach(p -> out.println(p + " – puissance " + p.getPuissance()));
    }

    void voirDetails() {
        out.println(choisirPersonnage("Personnage :").description());
    }

    void modifierPersonnage() {
        Personnage p = choisirPersonnage("Personnage à modifier :");
        out.println("1. Renommer  2. Gagner un niveau  3. Ajouter un bonus de statistiques  0. Retour");
        switch (lireEntier("Choix : ", 0, 3)) {
            case 1 -> {
                p.setNom(lireTexte("Nouveau nom : "));
                out.println("Personnage renommé : " + p.getNom());
            }
            case 2 -> {
                if (!gestionnaire.gagnerNiveau(p)) {
                    out.println(p.getNom() + " est déjà au niveau maximum.");
                }
            }
            case 3 -> {
                int max = GameConfig.getInstance().getStatMax();
                Statistiques bonus = new Statistiques(
                        lireEntier("Bonus de force : ", 0, max),
                        lireEntier("Bonus d'agilité : ", 0, max),
                        lireEntier("Bonus d'intelligence : ", 0, max),
                        lireEntier("Bonus de vitalité : ", 0, max));
                p.ajouterBonus(bonus);
                out.println("Statistiques : " + p.getStatistiques());
            }
            default -> {
            }
        }
    }

    void gererEquipements() {
        Personnage p = choisirPersonnage("Personnage :");
        out.println("Équipements actuels : " + p.getEquipements().values());
        out.println("1. Équiper l'arme de départ  2. Équiper l'armure de départ  3. Retirer l'arme");
        out.println("4. Retirer l'armure  5. Annuler la dernière action  0. Retour");
        EquipmentFactory fabrique = Fabriques.pour(p.getClasse()).getFabriqueEquipements();
        switch (lireEntier("Choix : ", 0, 5)) {
            case 1 -> historique.executer(new EquiperAction(p, fabrique.creerArme()));
            case 2 -> historique.executer(new EquiperAction(p, fabrique.creerArmure()));
            case 3 -> historique.executer(new DesequiperAction(p, TypeEquipement.ARME));
            case 4 -> historique.executer(new DesequiperAction(p, TypeEquipement.ARMURE));
            case 5 -> annulerDerniereAction();
            default -> {
                return;
            }
        }
        out.println("Équipements : " + p.getEquipements().values());
    }

    void gererCompetences() {
        Personnage p = choisirPersonnage("Personnage :");
        out.println("Compétences actuelles : " + p.getCompetences());
        out.println("1. Apprendre une compétence  2. Oublier une compétence  0. Retour");
        switch (lireEntier("Choix : ", 0, 2)) {
            case 1 -> {
                Competence c = choisirDans("Compétences de la classe " + p.getClasse() + " :",
                        CompetenceCatalogue.pour(p.getClasse()));
                gestionnaire.attribuerCompetence(p, c);
            }
            case 2 -> {
                if (p.getCompetences().isEmpty()) {
                    out.println("Aucune compétence à oublier.");
                    return;
                }
                Competence c = choisirDans("Compétence à oublier :", p.getCompetences());
                p.retirerCompetence(c.getNom());
                out.println(p.getNom() + " oublie " + c.getNom());
            }
            default -> {
            }
        }
    }

    void bonusEtEnchantements() {
        Personnage p = choisirPersonnage("Personnage :");
        out.println("1. Enchanter l'arme (feu, +" + EnchantementFeuDecorator.BONUS_DEGATS + " dégâts)");
        out.println("2. Renforcer l'armure (+" + RenforcementDecorator.BONUS_DEFENSE + " défense)");
        out.println("3. Annuler la dernière action  0. Retour");
        switch (lireEntier("Choix : ", 0, 3)) {
            case 1 -> {
                Equipement arme = p.getEquipement(TypeEquipement.ARME)
                        .orElseThrow(() -> new IllegalStateException(p.getNom() + " n'a pas d'arme"));
                int avant = p.getDegats();
                historique.executer(new EquiperAction(p, new EnchantementFeuDecorator(arme)));
                out.println(p.getEquipement(TypeEquipement.ARME).orElseThrow()
                        + " – dégâts : " + avant + " -> " + p.getDegats());
            }
            case 2 -> {
                Equipement armure = p.getEquipement(TypeEquipement.ARMURE)
                        .orElseThrow(() -> new IllegalStateException(p.getNom() + " n'a pas d'armure"));
                int avant = p.getDefense();
                historique.executer(new EquiperAction(p, new RenforcementDecorator(armure)));
                out.println(p.getEquipement(TypeEquipement.ARMURE).orElseThrow()
                        + " – défense : " + avant + " -> " + p.getDefense());
            }
            case 3 -> annulerDerniereAction();
            default -> {
            }
        }
    }

    void choisirStrategie() {
        Personnage p = choisirPersonnage("Personnage :");
        StrategieCombat s = choisirDans("Stratégie (actuelle : " + p.getStrategie().getNom() + ") :", STRATEGIES);
        p.setStrategie(s);
        out.println(p.getNom() + " adopte la stratégie " + s.getNom());
    }

    void dupliquerPersonnage() {
        Personnage copie = gestionnaire.dupliquer(choisirPersonnage("Personnage à dupliquer :").getId());
        out.println(copie.description());
    }

    void supprimerPersonnage() {
        Personnage p = choisirPersonnage("Personnage à supprimer :");
        gestionnaire.supprimer(p.getId());
    }

    void comparerPersonnages() {
        Personnage a = choisirPersonnage("Premier personnage :");
        Personnage b = choisirPersonnage("Second personnage :");
        out.println(comparateur.comparer(a, b));
    }

    void simulerCombat() {
        Personnage a = choisirPersonnage("Premier combattant :");
        Personnage b = choisirPersonnage("Second combattant :");
        ResultatCombat r = simulateur.combattre(a, b);
        r.journal().forEach(out::println);
        if (r.egalite()) {
            out.println("Résultat : match nul après " + r.tours() + " tours");
        } else {
            out.println("Résultat : " + r.gagnant().getNom() + " gagne en " + r.tours() + " tours");
        }
    }

    void afficherRegles() {
        out.println(GameConfig.getInstance());
    }

    void afficherNotifications() {
        List<EvenementJeu> evenements = journal.getEvenements();
        if (evenements.isEmpty()) {
            out.println("Aucune notification.");
            return;
        }
        evenements.forEach(e -> out.println(" - " + e));
    }

    void chargerDemonstration() {
        gestionnaire.ajouter(new PersonnageBuilder(ClasseRpg.GUERRIER).nom("Thorin").race(Race.NAIN).niveau(5).build());
        gestionnaire.ajouter(new PersonnageBuilder(ClasseRpg.MAGE).nom("Gandalf").race(Race.HUMAIN).niveau(5).build());
        gestionnaire.ajouter(new PersonnageBuilder(ClasseRpg.ARCHER).nom("Legolas").race(Race.ELFE).niveau(8)
                .strategie(new StrategieOffensive()).build());
        out.println("Personnages de démonstration chargés.");
    }

    private void annulerDerniereAction() {
        historique.annulerDerniere().ifPresentOrElse(
                a -> out.println("Action annulée : " + a.getDescription()),
                () -> out.println("Aucune action à annuler."));
    }

    Personnage choisirPersonnage(String titre) {
        List<Personnage> liste = gestionnaire.lister();
        if (liste.isEmpty()) {
            throw new IllegalStateException("aucun personnage. Créez-en un (1) ou chargez la démonstration (15).");
        }
        return choisirDans(titre, liste);
    }

    private <T> T choisirDans(String titre, List<T> options) {
        out.println(titre);
        for (int i = 0; i < options.size(); i++) {
            out.println("  " + (i + 1) + ". " + options.get(i));
        }
        return options.get(lireEntier("Numéro : ", 1, options.size()) - 1);
    }

    private String lireLigne() {
        if (!scanner.hasNextLine()) {
            throw new FinEntreeException();
        }
        return scanner.nextLine().trim();
    }

    private int lireEntier(String invite, int min, int max) {
        out.print(invite);
        String saisie = lireLigne();
        int valeur;
        try {
            valeur = Integer.parseInt(saisie);
        } catch (NumberFormatException e) {
            throw new SaisieInvalideException("« " + saisie + " » n'est pas un nombre");
        }
        if (valeur < min || valeur > max) {
            throw new SaisieInvalideException("choisissez un nombre entre " + min + " et " + max);
        }
        return valeur;
    }

    private String lireTexte(String invite) {
        out.print(invite);
        String saisie = lireLigne();
        if (saisie.isEmpty()) {
            throw new SaisieInvalideException("le texte ne peut pas être vide");
        }
        return saisie;
    }

    private static final class SaisieInvalideException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        private SaisieInvalideException(String message) {
            super(message);
        }
    }

    private static final class FinEntreeException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}