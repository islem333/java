package com.heroforge.backend.service;

import com.heroforge.backend.persistance.EquipementPorte;

import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/**
 * Patron Commande (côté serveur) : avant chaque action sur l'équipement, on mémorise
 * l'état précédent pour pouvoir l'annuler. La pile est gardée en mémoire et partagée
 * par tous les clients ; elle est vidée au redémarrage du serveur.
 */
@Component
public class HistoriqueEquipement {

    /** État de l'équipement d'un personnage avant une action. */
    public record Instantane(Long personnageId, String description, List<EquipementPorte> avant) {
    }

    private static final int TAILLE_MAX = 100;

    private final Deque<Instantane> pile = new ArrayDeque<>();

    public synchronized void empiler(Long personnageId, String description, List<EquipementPorte> avant) {
        pile.push(new Instantane(personnageId, description, avant.stream().map(EquipementPorte::copie).toList()));
        while (pile.size() > TAILLE_MAX) {
            pile.removeLast();
        }
    }

    public synchronized Optional<Instantane> depiler() {
        return Optional.ofNullable(pile.poll());
    }

    public synchronized Optional<Instantane> sommet() {
        return Optional.ofNullable(pile.peek());
    }

    public synchronized int taille() {
        return pile.size();
    }

    /** Oublie les actions d'un personnage supprimé. */
    public synchronized void oublier(Long personnageId) {
        pile.removeIf(i -> i.personnageId().equals(personnageId));
    }
}
