package com.heroforge.model;

import com.heroforge.competence.Competence;
import com.heroforge.config.GameConfig;
import com.heroforge.equipement.Equipement;
import com.heroforge.equipement.TypeEquipement;
import com.heroforge.model.exception.CompetenceIncompatibleException;
import com.heroforge.model.exception.EquipementIncompatibleException;
import com.heroforge.model.exception.NiveauInvalideException;
import com.heroforge.model.exception.NomInvalideException;
import com.heroforge.strategie.StrategieCombat;
import com.heroforge.strategie.StrategieEquilibree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public abstract class Personnage implements Prototype<Personnage> {

    private static final AtomicInteger COMPTEUR = new AtomicInteger();

    private final String id;
    private String nom;
    private final Race race;
    private int niveau;
    private Statistiques statistiques;
    private final Map<TypeEquipement, Equipement> equipements;
    private final List<Competence> competences;
    private StrategieCombat strategie;

    protected Personnage(String nom, Race race, int niveau, Statistiques statistiques) {
        this.nom = verifierNom(nom);
        if (race == null) {
            throw new IllegalArgumentException("La race est obligatoire");
        }
        if (statistiques == null) {
            throw new IllegalArgumentException("Les statistiques sont obligatoires");
        }
        this.race = race;
        this.niveau = verifierNiveau(niveau);
        this.statistiques = new Statistiques(statistiques);
        this.equipements = new EnumMap<>(TypeEquipement.class);
        this.competences = new ArrayList<>();
        this.strategie = new StrategieEquilibree();
        this.id = nouvelId();
    }

    protected Personnage(Personnage autre) {
        Objects.requireNonNull(autre, "Personnage à copier null");
        this.id = nouvelId();
        this.nom = autre.nom + " (copie)";
        this.race = autre.race;
        this.niveau = autre.niveau;
        this.statistiques = new Statistiques(autre.statistiques);
        this.equipements = new EnumMap<>(TypeEquipement.class);
        this.equipements.putAll(autre.equipements);
        this.competences = new ArrayList<>(autre.competences);
        this.strategie = autre.strategie;
    }

    private static String nouvelId() {
        return "P" + COMPTEUR.incrementAndGet();
    }

    private static String verifierNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new NomInvalideException("Le nom du personnage ne peut pas être vide");
        }
        return nom.trim();
    }

    private static int verifierNiveau(int niveau) {
        GameConfig config = GameConfig.getInstance();
        if (!config.estNiveauValide(niveau)) {
            throw new NiveauInvalideException(
                    "Le niveau doit être compris entre 1 et " + config.getNiveauMax() + " (reçu : " + niveau + ")");
        }
        return niveau;
    }

    public abstract ClasseRpg getClasse();

    @Override
    public abstract Personnage copier();

    protected abstract int getAttributPrincipal();

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = verifierNom(nom);
    }

    public Race getRace() {
        return race;
    }

    public int getNiveau() {
        return niveau;
    }

    public void definirNiveau(int niveau) {
        this.niveau = verifierNiveau(niveau);
    }

    public Statistiques getStatistiques() {
        return new Statistiques(statistiques);
    }

    public void definirStatistiques(Statistiques statistiques) {
        this.statistiques = new Statistiques(Objects.requireNonNull(statistiques, "Statistiques null"));
    }

    public void ajouterBonus(Statistiques bonus) {
        this.statistiques = statistiques.plus(Objects.requireNonNull(bonus, "Bonus null"));
    }

    public boolean gagnerNiveau() {
        if (niveau >= GameConfig.getInstance().getNiveauMax()) {
            return false;
        }
        niveau++;
        statistiques = statistiques.plus(new Statistiques(1, 1, 1, 1));
        return true;
    }

    public Optional<Equipement> equiper(Equipement equipement) {
        if (equipement == null) {
            throw new IllegalArgumentException("L'équipement ne peut pas être null");
        }
        if (equipement.getClasseCompatible() != getClasse()) {
            throw new EquipementIncompatibleException(equipement.getNom() + " est réservé à la classe "
                    + equipement.getClasseCompatible() + " : un " + getClasse() + " ne peut pas l'équiper");
        }
        return Optional.ofNullable(equipements.put(equipement.getType(), equipement));
    }

    public Optional<Equipement> retirer(TypeEquipement type) {
        return Optional.ofNullable(equipements.remove(Objects.requireNonNull(type, "Type null")));
    }

    public Optional<Equipement> getEquipement(TypeEquipement type) {
        return Optional.ofNullable(equipements.get(type));
    }

    public Map<TypeEquipement, Equipement> getEquipements() {
        return Collections.unmodifiableMap(equipements);
    }

    public void ajouterCompetence(Competence competence) {
        if (competence == null) {
            throw new IllegalArgumentException("La compétence ne peut pas être null");
        }
        if (competence.getClasseRequise() != getClasse()) {
            throw new CompetenceIncompatibleException(competence.getNom() + " est réservée à la classe "
                    + competence.getClasseRequise() + " : un " + getClasse() + " ne peut pas l'apprendre");
        }
        if (possedeCompetence(competence.getNom())) {
            throw new CompetenceIncompatibleException(nom + " possède déjà la compétence " + competence.getNom());
        }
        competences.add(competence);
    }

    public boolean retirerCompetence(String nomCompetence) {
        return competences.removeIf(c -> c.getNom().equalsIgnoreCase(nomCompetence));
    }

    public boolean possedeCompetence(String nomCompetence) {
        return competences.stream().anyMatch(c -> c.getNom().equalsIgnoreCase(nomCompetence));
    }

    public List<Competence> getCompetences() {
        return Collections.unmodifiableList(competences);
    }

    public StrategieCombat getStrategie() {
        return strategie;
    }

    public void setStrategie(StrategieCombat strategie) {
        if (strategie == null) {
            throw new IllegalArgumentException("La stratégie ne peut pas être null");
        }
        this.strategie = strategie;
    }

    public int getPointsDeVie() {
        return GameConfig.getInstance().getPvBase() + statistiques.getVitalite() * 10 + niveau * 5;
    }

    public int getDegats() {
        int bonus = equipements.values().stream().mapToInt(Equipement::getBonusDegats).sum();
        return getAttributPrincipal() + niveau + bonus;
    }

    public int getDefense() {
        int bonus = equipements.values().stream().mapToInt(Equipement::getBonusDefense).sum();
        return statistiques.getVitalite() / 2 + bonus;
    }

    public int getPuissance() {
        return getPointsDeVie() / 10 + getDegats() * 2 + getDefense();
    }

    public String description() {
        String sep = System.lineSeparator();
        String equip = equipements.isEmpty() ? "aucun"
                : equipements.values().stream().map(Object::toString).collect(Collectors.joining(", "));
        String comp = competences.isEmpty() ? "aucune"
                : competences.stream().map(Competence::getNom).collect(Collectors.joining(", "));
        return "[" + id + "] " + nom + " – " + getClasse() + " " + race + ", niveau " + niveau + sep
                + "  Statistiques : " + statistiques + sep
                + "  PV : " + getPointsDeVie() + " | Dégâts : " + getDegats()
                + " | Défense : " + getDefense() + " | Puissance : " + getPuissance() + sep
                + "  Équipements : " + equip + sep
                + "  Compétences : " + comp + sep
                + "  Stratégie : " + strategie.getNom();
    }

    @Override
    public String toString() {
        return "[" + id + "] " + nom + " (" + getClasse() + " " + race + ", niv. " + niveau + ")";
    }
}