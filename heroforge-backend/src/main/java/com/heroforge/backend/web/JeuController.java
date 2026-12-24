package com.heroforge.backend.web;

import com.heroforge.api.CombatDto;
import com.heroforge.api.CombatRequest;
import com.heroforge.api.CompetenceDto;
import com.heroforge.api.EvenementDto;
import com.heroforge.api.HistoriqueDto;
import com.heroforge.api.MessageDto;
import com.heroforge.api.ReglesDto;
import com.heroforge.backend.service.CombatService;
import com.heroforge.backend.service.EvenementService;
import com.heroforge.backend.service.PersonnageService;
import com.heroforge.backend.service.ReglesService;
import com.heroforge.competence.CompetenceCatalogue;
import com.heroforge.model.ClasseRpg;
import com.heroforge.strategie.Strategies;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Combats, journal, historique d'actions, règles et référentiels : {@code /api/...}. */
@RestController
@RequestMapping("/api")
public class JeuController {

    private final CombatService combats;
    private final EvenementService evenements;
    private final PersonnageService personnages;
    private final ReglesService regles;

    public JeuController(CombatService combats, EvenementService evenements,
                         PersonnageService personnages, ReglesService regles) {
        this.combats = combats;
        this.evenements = evenements;
        this.personnages = personnages;
        this.regles = regles;
    }

    // ----- Combat ----------------------------------------------------------------------

    @PostMapping("/combats")
    public CombatDto combattre(@RequestBody CombatRequest req) {
        return combats.combattre(req);
    }

    // ----- Journal des événements ------------------------------------------------------

    @GetMapping("/evenements")
    public List<EvenementDto> evenements() {
        return evenements.lister();
    }

    @DeleteMapping("/evenements")
    public ResponseEntity<Void> viderEvenements() {
        evenements.vider();
        return ResponseEntity.noContent().build();
    }

    // ----- Historique d'actions (annulation) -------------------------------------------

    @GetMapping("/actions")
    public HistoriqueDto historique() {
        return personnages.historique();
    }

    @PostMapping("/actions/annuler")
    public MessageDto annuler() {
        return personnages.annulerDerniereAction();
    }

    // ----- Règles ------------------------------------------------------------------------

    @GetMapping("/regles")
    public ReglesDto regles() {
        return regles.lire();
    }

    @PutMapping("/regles")
    public ReglesDto modifierRegles(@RequestBody ReglesDto nouvelles) {
        return regles.modifier(nouvelles);
    }

    @PostMapping("/regles/reinitialiser")
    public ReglesDto reinitialiserRegles() {
        return regles.reinitialiser();
    }

    // ----- Référentiels ------------------------------------------------------------------

    @GetMapping("/referentiel/strategies")
    public List<String> strategies() {
        return Strategies.noms();
    }

    @GetMapping("/referentiel/competences/{classe}")
    public List<CompetenceDto> competences(@PathVariable ClasseRpg classe) {
        return CompetenceCatalogue.pour(classe).stream()
                .map(c -> new CompetenceDto(c.getNom(), c.toString()))
                .toList();
    }
}
