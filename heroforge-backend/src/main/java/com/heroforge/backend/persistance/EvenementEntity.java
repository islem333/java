package com.heroforge.backend.persistance;

import com.heroforge.observer.TypeEvenement;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Notification du jeu enregistrée par l'observateur base de données. */
@Entity
@Table(name = "evenement")
public class EvenementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeEvenement type;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime date;

    protected EvenementEntity() {
        // requis par JPA
    }

    public EvenementEntity(TypeEvenement type, String message, LocalDateTime date) {
        this.type = type;
        this.message = message.length() > 500 ? message.substring(0, 500) : message;
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public TypeEvenement getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
