package tn.esprit.autoloc.exception;

/** Règle métier violée par l'état actuel des données (doublon, affectation impossible...) : HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
