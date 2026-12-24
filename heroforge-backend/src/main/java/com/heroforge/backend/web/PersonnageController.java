package com.heroforge.backend.web;

import com.heroforge.api.CreationPersonnageRequest;
import com.heroforge.api.PersonnageDto;
import com.heroforge.api.StatistiquesDto;
import com.heroforge.api.TexteRequest;
import com.heroforge.backend.service.PersonnageService;
import com.heroforge.equipement.TypeEquipement;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/** Points d'accès REST sur les personnages : {@code /api/personnages}. */
@RestController
@RequestMapping("/api/personnages")
public class PersonnageController {

    private final PersonnageService service;

    public PersonnageController(PersonnageService service) {
        this.service = service;
    }

    @GetMapping
    public List<PersonnageDto> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public PersonnageDto trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    public ResponseEntity<PersonnageDto> creer(@RequestBody CreationPersonnageRequest req) {
        PersonnageDto cree = service.creer(req);
        return ResponseEntity.created(URI.create("/api/personnages/" + cree.id())).body(cree);
    }

    @PostMapping("/demo")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public List<PersonnageDto> demo() {
        return service.chargerDemonstration();
    }

    @PostMapping("/{id}/dupliquer")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public PersonnageDto dupliquer(@PathVariable Long id) {
        return service.dupliquer(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/nom")
    public PersonnageDto renommer(@PathVariable Long id, @RequestBody TexteRequest req) {
        return service.renommer(id, req == null ? null : req.valeur());
    }

    @PostMapping("/{id}/niveau")
    public PersonnageDto gagnerNiveau(@PathVariable Long id) {
        return service.gagnerNiveau(id);
    }

    @PostMapping("/{id}/bonus")
    public PersonnageDto ajouterBonus(@PathVariable Long id, @RequestBody StatistiquesDto bonus) {
        return service.ajouterBonus(id, bonus);
    }

    @PutMapping("/{id}/strategie")
    public PersonnageDto changerStrategie(@PathVariable Long id, @RequestBody TexteRequest req) {
        return service.changerStrategie(id, req == null ? null : req.valeur());
    }

    // ----- Équipement ------------------------------------------------------------------

    /** Équipe l'arme ou l'armure de départ de la classe. {@code type} = ARME ou ARMURE. */
    @PostMapping("/{id}/equipements/{type}")
    public PersonnageDto equiper(@PathVariable Long id, @PathVariable TypeEquipement type) {
        return service.equiperDepart(id, type);
    }

    @DeleteMapping("/{id}/equipements/{type}")
    public PersonnageDto retirer(@PathVariable Long id, @PathVariable TypeEquipement type) {
        return service.retirer(id, type);
    }

    /** Arme : enchantement de feu ; armure : renforcement. */
    @PostMapping("/{id}/equipements/{type}/amelioration")
    public PersonnageDto ameliorer(@PathVariable Long id, @PathVariable TypeEquipement type) {
        return service.ameliorer(id, type);
    }

    // ----- Compétences -----------------------------------------------------------------

    @PostMapping("/{id}/competences")
    public PersonnageDto apprendre(@PathVariable Long id, @RequestBody TexteRequest req) {
        return service.apprendre(id, req == null ? null : req.valeur());
    }

    @DeleteMapping("/{id}/competences")
    public PersonnageDto oublier(@PathVariable Long id, @RequestParam("nom") String nom) {
        return service.oublier(id, nom);
    }
}
