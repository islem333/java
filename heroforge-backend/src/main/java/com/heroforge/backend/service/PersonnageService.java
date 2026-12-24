package com.heroforge.backend.service;

import com.heroforge.api.CreationPersonnageRequest;
import com.heroforge.api.HistoriqueDto;
import com.heroforge.api.MessageDto;
import com.heroforge.api.PersonnageDto;
import com.heroforge.api.StatistiquesDto;
import com.heroforge.backend.persistance.EquipementPorte;
import com.heroforge.backend.persistance.PersonnageEntity;
import com.heroforge.backend.persistance.PersonnageRepository;
import com.heroforge.builder.PersonnageBuilder;
import com.heroforge.competence.Competence;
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
import com.heroforge.observer.SujetEvenements;
import com.heroforge.observer.TypeEvenement;
import com.heroforge.strategie.Strategies;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Cas d'utilisation sur les personnages. Remplace, côté serveur, le
 * GestionnairePersonnages en mémoire : les données sont lues et écrites en base.
 */
@Service
@Transactional
public class PersonnageService {

    private final PersonnageRepository repository;
    private final PersonnageMapper mapper;
    private final SujetEvenements sujet;
    private final HistoriqueEquipement historique;

    public PersonnageService(PersonnageRepository repository, PersonnageMapper mapper,
                             SujetEvenements sujet, HistoriqueEquipement historique) {
        this.repository = repository;
        this.mapper = mapper;
        this.sujet = sujet;
        this.historique = historique;
    }

    // ----- Lecture ----------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<PersonnageDto> lister() {
        return repository.findAllByOrderByIdAsc().stream().map(mapper::versDto).toList();
    }

    @Transactional(readOnly = true)
    public PersonnageDto trouver(Long id) {
        return mapper.versDto(charger(id));
    }

    // ----- Création / duplication / suppression ---------------------------------------

    public PersonnageDto creer(CreationPersonnageRequest req) {
        if (req == null || req.classe() == null) {
            throw new IllegalArgumentException("La classe du personnage est obligatoire");
        }
        Personnage p = new PersonnageBuilder(req.classe())
                .nom(req.nom())
                .race(req.race() == null ? Race.HUMAIN : req.race())
                .niveau(req.niveau() <= 0 ? 1 : req.niveau())
                .strategie(Strategies.parNom(req.strategie()))
                .build();
        PersonnageEntity e = repository.save(mapper.nouvelleEntite(p));
        sujet.publier(TypeEvenement.PERSONNAGE_CREE, p.getNom() + " (" + p.getClasse()
                + ") a été créé avec l'identifiant " + e.getId());
        return mapper.versDto(p, e.getId());
    }

    public PersonnageDto dupliquer(Long id) {
        PersonnageEntity original = charger(id);
        Personnage copie = mapper.versDomaine(original).copier();
        PersonnageEntity e = repository.save(mapper.nouvelleEntite(copie));
        sujet.publier(TypeEvenement.PERSONNAGE_DUPLIQUE,
                original.getNom() + " a été dupliqué : " + copie.getNom() + " [" + e.getId() + "]");
        return mapper.versDto(copie, e.getId());
    }

    public void supprimer(Long id) {
        PersonnageEntity e = charger(id);
        repository.delete(e);
        historique.oublier(id);
        sujet.publier(TypeEvenement.PERSONNAGE_SUPPRIME, e.getNom() + " a été supprimé");
    }

    public List<PersonnageDto> chargerDemonstration() {
        return List.of(
                creer(new CreationPersonnageRequest("Thorin", ClasseRpg.GUERRIER, Race.NAIN, 5, null)),
                creer(new CreationPersonnageRequest("Gandalf", ClasseRpg.MAGE, Race.HUMAIN, 5, null)),
                creer(new CreationPersonnageRequest("Legolas", ClasseRpg.ARCHER, Race.ELFE, 8, "Offensive")),
                creer(new CreationPersonnageRequest("Shara", ClasseRpg.ASSASSIN, Race.ORC, 6, null)));
    }

    // ----- Modifications ---------------------------------------------------------------

    public PersonnageDto renommer(Long id, String nom) {
        return modifier(id, p -> p.setNom(nom));
    }

    public PersonnageDto gagnerNiveau(Long id) {
        return modifier(id, p -> {
            if (!p.gagnerNiveau()) {
                throw new IllegalStateException(p.getNom() + " est déjà au niveau maximum");
            }
            sujet.publier(TypeEvenement.MONTEE_NIVEAU, p.getNom() + " passe au niveau " + p.getNiveau());
        });
    }

    public PersonnageDto ajouterBonus(Long id, StatistiquesDto b) {
        if (b == null) {
            throw new IllegalArgumentException("Bonus manquant");
        }
        return modifier(id, p -> p.ajouterBonus(
                new Statistiques(b.force(), b.agilite(), b.intelligence(), b.vitalite())));
    }

    public PersonnageDto changerStrategie(Long id, String strategie) {
        return modifier(id, p -> p.setStrategie(Strategies.parNom(strategie)));
    }

    // ----- Compétences ------------------------------------------------------------------

    public PersonnageDto apprendre(Long id, String nomCompetence) {
        return modifier(id, p -> {
            Competence c = PersonnageMapper.competence(p.getClasse(), nomCompetence);
            p.ajouterCompetence(c);
            sujet.publier(TypeEvenement.NOUVELLE_COMPETENCE, p.getNom() + " apprend la compétence " + c.getNom());
        });
    }

    public PersonnageDto oublier(Long id, String nomCompetence) {
        return modifier(id, p -> {
            if (!p.retirerCompetence(nomCompetence)) {
                throw new IllegalArgumentException(p.getNom() + " ne possède pas la compétence " + nomCompetence);
            }
        });
    }

    // ----- Équipement (annulable) -------------------------------------------------------

    public PersonnageDto equiperDepart(Long id, TypeEquipement type) {
        return modifierAnnulable(id, p -> {
            EquipmentFactory f = Fabriques.pour(p.getClasse()).getFabriqueEquipements();
            Equipement eq = type == TypeEquipement.ARME ? f.creerArme() : f.creerArmure();
            p.equiper(eq);
            return p.getNom() + " équipe " + eq.getNom();
        });
    }

    public PersonnageDto retirer(Long id, TypeEquipement type) {
        return modifierAnnulable(id, p -> {
            Equipement eq = p.retirer(type).orElseThrow(() ->
                    new IllegalStateException(p.getNom() + " n'a pas d'équipement de type " + type));
            return p.getNom() + " retire " + eq.getNom();
        });
    }

    /** Arme : enchantement de feu ; armure : renforcement (patron Décorateur). */
    public PersonnageDto ameliorer(Long id, TypeEquipement type) {
        return modifierAnnulable(id, p -> {
            Equipement eq = p.getEquipement(type).orElseThrow(() ->
                    new IllegalStateException(p.getNom() + " n'a pas d'équipement de type " + type));
            Equipement ameliore = type == TypeEquipement.ARME
                    ? new EnchantementFeuDecorator(eq)
                    : new RenforcementDecorator(eq);
            p.equiper(ameliore);
            return p.getNom() + " améliore " + eq.getNom();
        });
    }

    public MessageDto annulerDerniereAction() {
        return historique.depiler().map(i -> {
            PersonnageEntity e = repository.findById(i.personnageId()).orElse(null);
            if (e == null) {
                return new MessageDto("Action ignorée (personnage supprimé) : " + i.description());
            }
            e.getEquipements().clear();
            i.avant().forEach(eq -> e.getEquipements().add(eq.copie()));
            return new MessageDto("Action annulée : " + i.description());
        }).orElse(new MessageDto("Aucune action à annuler."));
    }

    @Transactional(readOnly = true)
    public HistoriqueDto historique() {
        return new HistoriqueDto(historique.taille(),
                historique.sommet().map(HistoriqueEquipement.Instantane::description).orElse(null));
    }

    // ----- Outils ----------------------------------------------------------------------

    public PersonnageEntity charger(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Identifiant de personnage manquant");
        }
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun personnage avec l'identifiant " + id));
    }

    /** Charge l'objet métier, applique l'opération (qui valide), puis enregistre. */
    private PersonnageDto modifier(Long id, Consumer<Personnage> operation) {
        PersonnageEntity e = charger(id);
        Personnage p = mapper.versDomaine(e);
        operation.accept(p);
        mapper.copierVersEntite(p, e);
        return mapper.versDto(p, e.getId());
    }

    /** Comme {@link #modifier}, en mémorisant l'équipement d'avant pour pouvoir annuler. */
    private PersonnageDto modifierAnnulable(Long id, Function<Personnage, String> operation) {
        PersonnageEntity e = charger(id);
        List<EquipementPorte> avant = e.getEquipements().stream().map(EquipementPorte::copie).toList();
        Personnage p = mapper.versDomaine(e);
        String description = operation.apply(p);
        mapper.copierVersEntite(p, e);
        historique.empiler(e.getId(), description, avant);
        return mapper.versDto(p, e.getId());
    }
}
