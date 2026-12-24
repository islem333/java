package com.heroforge.client.ui;

import com.fasterxml.jackson.core.type.TypeReference;
import com.heroforge.api.CombatDto;
import com.heroforge.api.CombatRequest;
import com.heroforge.api.CompetenceDto;
import com.heroforge.api.CreationPersonnageRequest;
import com.heroforge.api.EvenementDto;
import com.heroforge.api.HistoriqueDto;
import com.heroforge.api.MessageDto;
import com.heroforge.api.PersonnageDto;
import com.heroforge.api.ReglesDto;
import com.heroforge.api.StatistiquesDto;
import com.heroforge.api.TexteRequest;
import com.heroforge.client.ApiClient;
import com.heroforge.equipement.TypeEquipement;
import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Race;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Façade entre l'interface JavaFX et le serveur REST.
 * Les vues ne connaissent que cette classe : chaque méthode correspond à un appel HTTP.
 * Les listes observables (personnages, notifications) sont rechargées depuis le serveur
 * par {@link #rafraichir()}.
 */
public class ContexteJeu {

    private static final TypeReference<List<PersonnageDto>> LISTE_PERSONNAGES = new TypeReference<>() { };
    private static final TypeReference<List<EvenementDto>> LISTE_EVENEMENTS = new TypeReference<>() { };
    private static final TypeReference<List<CompetenceDto>> LISTE_COMPETENCES = new TypeReference<>() { };
    private static final TypeReference<List<String>> LISTE_TEXTES = new TypeReference<>() { };

    private final ApiClient api;
    private final ObservableList<PersonnageDto> personnages = FXCollections.observableArrayList();
    private final ObservableList<EvenementDto> notifications = FXCollections.observableArrayList();
    private final Map<ClasseRpg, List<CompetenceDto>> catalogues = new EnumMap<>(ClasseRpg.class);

    private ReglesDto regles = new ReglesDto(50, 100, 30, 50);
    private HistoriqueDto historique = new HistoriqueDto(0, null);
    private List<String> strategies = List.of("Équilibrée", "Offensive", "Défensive");

    public ContexteJeu(ApiClient api) {
        this.api = api;
    }

    public String getAdresseServeur() {
        return api.getBaseUrl();
    }

    // ----- Données mises en cache ---------------------------------------------------------

    public ObservableList<PersonnageDto> getPersonnages() {
        return personnages;
    }

    public ObservableList<EvenementDto> getNotifications() {
        return notifications;
    }

    public ReglesDto getRegles() {
        return regles;
    }

    public HistoriqueDto getHistorique() {
        return historique;
    }

    public List<String> getStrategies() {
        return strategies;
    }

    /** Recharge tout depuis le serveur (lève ApiException si le serveur est injoignable). */
    public void rafraichir() {
        personnages.setAll(api.get("/personnages", LISTE_PERSONNAGES));
        List<EvenementDto> evts = api.get("/evenements", LISTE_EVENEMENTS);
        // Ne remplace la liste que si elle a changé (évite de faire défiler le journal).
        if (!evts.equals(notifications)) {
            notifications.setAll(evts);
        }
        regles = api.get("/regles", ReglesDto.class);
        historique = api.get("/actions", HistoriqueDto.class);
    }

    /** Données de référence, chargées une fois au démarrage. */
    public void chargerReferentiels() {
        strategies = api.get("/referentiel/strategies", LISTE_TEXTES);
    }

    public List<CompetenceDto> catalogue(ClasseRpg classe) {
        return catalogues.computeIfAbsent(classe,
                c -> api.get("/referentiel/competences/" + c.name(), LISTE_COMPETENCES));
    }

    // ----- Personnages -----------------------------------------------------------------------

    public PersonnageDto creer(ClasseRpg classe, String nom, Race race, int niveau, String strategie) {
        return api.post("/personnages", new CreationPersonnageRequest(nom, classe, race, niveau, strategie),
                PersonnageDto.class);
    }

    public PersonnageDto dupliquer(PersonnageDto p) {
        return api.post(chemin(p) + "/dupliquer", null, PersonnageDto.class);
    }

    public void supprimer(PersonnageDto p) {
        api.delete(chemin(p));
    }

    public void chargerDemonstration() {
        api.post("/personnages/demo", null, LISTE_PERSONNAGES);
    }

    public PersonnageDto renommer(PersonnageDto p, String nom) {
        return api.patch(chemin(p) + "/nom", new TexteRequest(nom), PersonnageDto.class);
    }

    public PersonnageDto gagnerNiveau(PersonnageDto p) {
        return api.post(chemin(p) + "/niveau", null, PersonnageDto.class);
    }

    public PersonnageDto ajouterBonus(PersonnageDto p, StatistiquesDto bonus) {
        return api.post(chemin(p) + "/bonus", bonus, PersonnageDto.class);
    }

    public PersonnageDto choisirStrategie(PersonnageDto p, String strategie) {
        return api.put(chemin(p) + "/strategie", new TexteRequest(strategie), PersonnageDto.class);
    }

    // ----- Équipement -------------------------------------------------------------------------

    public PersonnageDto equiperDepart(PersonnageDto p, TypeEquipement type) {
        return api.post(chemin(p) + "/equipements/" + type.name(), null, PersonnageDto.class);
    }

    public PersonnageDto retirer(PersonnageDto p, TypeEquipement type) {
        return api.delete(chemin(p) + "/equipements/" + type.name(), PersonnageDto.class);
    }

    public PersonnageDto ameliorer(PersonnageDto p, TypeEquipement type) {
        return api.post(chemin(p) + "/equipements/" + type.name() + "/amelioration", null, PersonnageDto.class);
    }

    public String annulerDerniereAction() {
        return api.post("/actions/annuler", null, MessageDto.class).message();
    }

    // ----- Compétences ------------------------------------------------------------------------

    public PersonnageDto apprendre(PersonnageDto p, String competence) {
        return api.post(chemin(p) + "/competences", new TexteRequest(competence), PersonnageDto.class);
    }

    public PersonnageDto oublier(PersonnageDto p, String competence) {
        return api.delete(chemin(p) + "/competences?nom=" + ApiClient.encoder(competence), PersonnageDto.class);
    }

    // ----- Combat, journal, règles ------------------------------------------------------------

    public CombatDto combattre(PersonnageDto a, PersonnageDto b) {
        return api.post("/combats", new CombatRequest(a.id(), b.id()), CombatDto.class);
    }

    public void viderNotifications() {
        api.delete("/evenements");
    }

    public ReglesDto modifierRegles(int niveauMax, int nbToursMax) {
        return api.put("/regles", new ReglesDto(niveauMax, regles.statMax(), nbToursMax, regles.pvBase()),
                ReglesDto.class);
    }

    public ReglesDto reinitialiserRegles() {
        return api.post("/regles/reinitialiser", null, ReglesDto.class);
    }

    private static String chemin(PersonnageDto p) {
        return "/personnages/" + p.id();
    }
}
