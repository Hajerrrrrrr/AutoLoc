package tn.esprit.autoloc.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.esprit.autoloc.exception.ConflictException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.web.dto.ErreurReponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gestion centralisée des erreurs de tous les contrôleurs.
 * Toutes les réponses d'erreur ont le même format : statut, message, horodatage (et erreurs par champ si validation).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 404 : ressource absente, y compris une référence (agenceId, vehiculeId...) introuvable. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErreurReponse> handleNotFound(ResourceNotFoundException ex) {
        return reponse(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    /** 400 : règle métier de saisie non respectée (ex. date de fin avant la date de début). */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErreurReponse> handleBadRequest(IllegalArgumentException ex) {
        return reponse(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
    }

    /** 409 : état des données incompatible avec l'opération (déjà affecté, contrat existant...). */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErreurReponse> handleConflict(ConflictException ex) {
        return reponse(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    /** 400 : contraintes de validation des DTO (@NotBlank, @Email, @Positive...), avec le détail par champ. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurReponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(erreur -> erreurs.putIfAbsent(erreur.getField(), erreur.getDefaultMessage()));
        return reponse(HttpStatus.BAD_REQUEST,
                "Données invalides : " + erreurs.size() + " erreur(s) de validation", erreurs);
    }

    /** 400 : JSON mal formé, date hors format AAAA-MM-JJ, valeur d'énumération inconnue. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurReponse> handleCorpsIllisible() {
        return reponse(HttpStatus.BAD_REQUEST,
                "Corps de la requête illisible : JSON mal formé, date hors format AAAA-MM-JJ ou valeur d'énumération invalide",
                null);
    }

    /** 400 : paramètre de chemin de mauvais type (ex. /agences/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurReponse> handleTypeInvalide(MethodArgumentTypeMismatchException ex) {
        return reponse(HttpStatus.BAD_REQUEST,
                "Paramètre '" + ex.getName() + "' invalide : '" + ex.getValue() + "'", null);
    }

    /** 409 : doublon sur un champ unique, ou suppression d'un enregistrement encore référencé. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurReponse> handleIntegrite(DataIntegrityViolationException ex) {
        log.warn("Violation d'intégrité : {}", ex.getMostSpecificCause().getMessage());
        return reponse(HttpStatus.CONFLICT,
                "Opération refusée : valeur déjà existante ou enregistrement encore référencé par d'autres données",
                null);
    }

    /**
     * Dernier filet de sécurité. Les erreurs HTTP standard de Spring MVC (405, 415, 404 d'URL inconnue...)
     * gardent leur statut d'origine ; tout le reste devient un 500 sans détail technique.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurReponse> handleAutres(Exception ex) {
        if (ex instanceof ErrorResponse erreurSpring) {
            String detail = erreurSpring.getBody().getDetail();
            return reponse(erreurSpring.getStatusCode(), detail != null ? detail : "Requête invalide", null);
        }
        log.error("Erreur interne non prévue", ex);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", null);
    }

    private ResponseEntity<ErreurReponse> reponse(HttpStatusCode statut, String message, Map<String, String> erreurs) {
        String horodatage = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        return ResponseEntity.status(statut).body(new ErreurReponse(statut.value(), message, horodatage, erreurs));
    }
}
