package com.heroforge.backend.service;

import com.heroforge.api.CombatDto;
import com.heroforge.api.CombatRequest;
import com.heroforge.backend.persistance.PersonnageEntity;
import com.heroforge.model.Personnage;
import com.heroforge.service.ResultatCombat;
import com.heroforge.service.SimulateurCombat;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lance un combat avec le SimulateurCombat du core et enregistre la montée de niveau du gagnant. */
@Service
@Transactional
public class CombatService {

    private final PersonnageService personnages;
    private final PersonnageMapper mapper;
    private final SimulateurCombat simulateur;

    public CombatService(PersonnageService personnages, PersonnageMapper mapper, SimulateurCombat simulateur) {
        this.personnages = personnages;
        this.mapper = mapper;
        this.simulateur = simulateur;
    }

    public CombatDto combattre(CombatRequest req) {
        if (req == null || req.premierId() == null || req.secondId() == null) {
            throw new IllegalArgumentException("Les deux combattants sont obligatoires");
        }
        if (req.premierId().equals(req.secondId())) {
            throw new IllegalArgumentException("Un personnage ne peut pas combattre contre lui-même");
        }
        PersonnageEntity ea = personnages.charger(req.premierId());
        PersonnageEntity eb = personnages.charger(req.secondId());
        Personnage a = mapper.versDomaine(ea);
        Personnage b = mapper.versDomaine(eb);
        int pvA = a.getPointsDeVie();
        int pvB = b.getPointsDeVie();
        String nomA = a.getNom();
        String nomB = b.getNom();

        ResultatCombat r = simulateur.combattre(a, b);

        // Le gagnant a pu monter de niveau : on enregistre les deux combattants.
        mapper.copierVersEntite(a, ea);
        mapper.copierVersEntite(b, eb);

        Long gagnantId = null;
        String gagnant = null;
        if (!r.egalite()) {
            gagnantId = r.gagnant() == a ? ea.getId() : eb.getId();
            gagnant = r.gagnant().getNom();
        }
        return new CombatDto(ea.getId(), nomA, pvA, eb.getId(), nomB, pvB,
                gagnantId, gagnant, r.tours(), r.egalite(), r.journal());
    }
}
