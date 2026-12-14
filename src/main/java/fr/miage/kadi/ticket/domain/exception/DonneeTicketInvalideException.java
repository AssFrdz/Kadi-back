package fr.miage.kadi.ticket.domain.exception;

/** Levée quand un objet du domaine refuse une valeur absurde dès sa construction. */
public class DonneeTicketInvalideException extends RuntimeException {

    public DonneeTicketInvalideException(String message) {
        super(message);
    }
}
