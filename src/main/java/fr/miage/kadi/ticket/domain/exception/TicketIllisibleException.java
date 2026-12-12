package fr.miage.kadi.ticket.domain.exception;

/** Levée quand le texte lu ne contient ni article ni total : l'API répond 422. */
public class TicketIllisibleException extends RuntimeException {

    public TicketIllisibleException(String message) {
        super(message);
    }
}
