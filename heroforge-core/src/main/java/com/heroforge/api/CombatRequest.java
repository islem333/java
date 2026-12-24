package com.heroforge.api;

/** Corps de {@code POST /api/combats}. */
public record CombatRequest(Long premierId, Long secondId) {
}
