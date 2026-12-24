package com.heroforge.backend.service;

import com.heroforge.api.EquipementDto;
import com.heroforge.api.PersonnageDto;
import com.heroforge.api.StatistiquesDto;
import com.heroforge.backend.persistance.EquipementPorte;
import com.heroforge.backend.persistance.PersonnageEntity;
import com.heroforge.competence.Competence;
import com.heroforge.competence.CompetenceCatalogue;
import com.heroforge.equipement.Equipement;
import com.heroforge.equipement.EquipementCodec;
import com.heroforge.equipement.EquipmentFactory;
import com.heroforge.equipement.TypeEquipement;
import com.heroforge.factory.Fabriques;
import com.heroforge.model.ClasseRpg;
import com.heroforge.model.Personnage;
import com.heroforge.model.Statistiques;
import com.heroforge.strategie.Strategies;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Conversions entre les trois représentations d'un personnage :
 * <ul>
 *     <li>{@link PersonnageEntity} : ligne en base (JPA) ;</li>
 *     <li>{@link Personnage} : objet métier du module core, qui contient toutes les règles ;</li>
 *     <li>{@link PersonnageDto} : objet JSON envoyé au client.</li>
 * </ul>
 * Le serveur ne modifie jamais une entité « à la main » : il la convertit en objet métier,
 * applique l'opération (qui fait les validations), puis recopie le résultat dans l'entité.
 */
@Component
public class PersonnageMapper {

    /** Reconstruit l'objet métier à partir de la base (fabrique + décorateurs + catalogue). */
    public Personnage versDomaine(PersonnageEntity e) {
        ClasseRpg classe = e.getClasse();
        Personnage p = Fabriques.pour(classe).creer(e.getNom(), e.getRace());
        p.definirNiveau(e.getNiveau());
        p.definirStatistiques(new Statistiques(e.getForce(), e.getAgilite(), e.getIntelligence(), e.getVitalite()));
        p.setStrategie(Strategies.parNom(e.getStrategie()));

        EquipmentFactory fabrique = Fabriques.pour(classe).getFabriqueEquipements();
        for (EquipementPorte porte : e.getEquipements()) {
            Equipement base = porte.getType() == TypeEquipement.ARME ? fabrique.creerArme() : fabrique.creerArmure();
            p.equiper(EquipementCodec.reconstruire(base, porte.getListeDecorations()));
        }
        for (String nom : e.getCompetences()) {
            p.ajouterCompetence(competence(classe, nom));
        }
        return p;
    }

    /** Recopie l'état de l'objet métier dans l'entité (la classe et la race ne changent jamais). */
    public void copierVersEntite(Personnage p, PersonnageEntity e) {
        e.setNom(p.getNom());
        e.setNiveau(p.getNiveau());
        Statistiques s = p.getStatistiques();
        e.setStatistiques(s.getForce(), s.getAgilite(), s.getIntelligence(), s.getVitalite());
        e.setStrategie(p.getStrategie().getNom());

        e.getEquipements().clear();
        for (Equipement eq : p.getEquipements().values()) {
            e.getEquipements().add(new EquipementPorte(eq.getType(), EquipementCodec.decorations(eq)));
        }
        e.getCompetences().clear();
        for (Competence c : p.getCompetences()) {
            e.getCompetences().add(c.getNom());
        }
    }

    public PersonnageEntity nouvelleEntite(Personnage p) {
        PersonnageEntity e = new PersonnageEntity(p.getClasse(), p.getRace());
        copierVersEntite(p, e);
        return e;
    }

    public PersonnageDto versDto(Personnage p, Long id) {
        Statistiques s = p.getStatistiques();
        List<EquipementDto> equipements = p.getEquipements().values().stream()
                .map(PersonnageMapper::versDto)
                .toList();
        List<String> competences = p.getCompetences().stream().map(Competence::getNom).toList();
        return new PersonnageDto(id, p.getNom(), p.getClasse(), p.getRace(), p.getNiveau(),
                new StatistiquesDto(s.getForce(), s.getAgilite(), s.getIntelligence(), s.getVitalite()),
                p.getPointsDeVie(), p.getDegats(), p.getDefense(), p.getPuissance(),
                p.getStrategie().getNom(), equipements, competences);
    }

    public PersonnageDto versDto(PersonnageEntity e) {
        return versDto(versDomaine(e), e.getId());
    }

    static EquipementDto versDto(Equipement eq) {
        return new EquipementDto(eq.getType(), eq.getNom(), eq.getBonusDegats(), eq.getBonusDefense(),
                EquipementCodec.decorations(eq));
    }

    /** Retrouve une compétence du catalogue de la classe par son nom. */
    static Competence competence(ClasseRpg classe, String nom) {
        return CompetenceCatalogue.pour(classe).stream()
                .filter(c -> c.getNom().equalsIgnoreCase(nom == null ? "" : nom.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Compétence inconnue pour la classe " + classe + " : " + nom));
    }
}
