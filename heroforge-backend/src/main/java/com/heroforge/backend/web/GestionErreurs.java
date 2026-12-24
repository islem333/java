package com.heroforge.backend.web;

import com.heroforge.api.ErreurDto;
import com.heroforge.backend.service.RessourceIntrouvableException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Transforme les exceptions en réponses JSON {@code {statut, message}}.
 * Les exceptions métier du core (NomInvalideException, EquipementIncompatibleException...)
 * héritent d'IllegalArgumentException et donnent donc une erreur 400 avec leur message.
 */
@RestControllerAdvice
public class GestionErreurs {

    private static final Logger LOG = LoggerFactory.getLogger(GestionErreurs.class);

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurDto> introuvable(RessourceIntrouvableException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<ErreurDto> requeteInvalide(RuntimeException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurDto> parametreInvalide(MethodArgumentTypeMismatchException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Valeur invalide pour « " + e.getName() + " » : " + e.getValue());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurDto> corpsIllisible(HttpMessageNotReadableException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Corps de requête JSON invalide");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErreurDto> routeInconnue(NoResourceFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, "Adresse inconnue : /" + e.getResourcePath());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurDto> erreurInterne(Exception e) {
        // Exceptions de Spring MVC qui portent déjà un statut (405, 415...)
        if (e instanceof ErrorResponse er) {
            return reponse(HttpStatus.valueOf(er.getStatusCode().value()), e.getMessage());
        }
        LOG.error("Erreur interne", e);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur : " + e.getMessage());
    }

    private static ResponseEntity<ErreurDto> reponse(HttpStatus statut, String message) {
        return ResponseEntity.status(statut).body(new ErreurDto(statut.value(), message));
    }
}
