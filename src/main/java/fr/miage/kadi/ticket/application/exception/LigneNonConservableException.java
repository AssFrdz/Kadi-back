package fr.miage.kadi.ticket.application.exception;

/** Seule une ligne inconnue du ticket peut devenir un besoin personnalisé. */
public class LigneNonConservableException extends RuntimeException {

    public LigneNonConservableException(String message) {
        super(message);
    }
}
