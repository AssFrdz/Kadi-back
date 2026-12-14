package fr.miage.kadi.ticket.domain.exception;

/** Levée quand l'utilisateur importe une seconde fois un ticket de même empreinte : l'API répond 409. */
public class TicketDejaImporteException extends RuntimeException {

    public TicketDejaImporteException(String message) {
        super(message);
    }
}
