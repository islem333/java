package com.heroforge.api;

import com.heroforge.observer.TypeEvenement;

/** Notification enregistrée en base ; {@code date} au format ISO-8601. */
public record EvenementDto(Long id, TypeEvenement type, String message, String date) {
}
