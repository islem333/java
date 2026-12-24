package com.heroforge.api;

/** Corps des réponses d'erreur de l'API (4xx / 5xx). */
public record ErreurDto(int statut, String message) {
}
