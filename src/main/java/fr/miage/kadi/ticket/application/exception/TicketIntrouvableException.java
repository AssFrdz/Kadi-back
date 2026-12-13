package fr.miage.kadi.ticket.application.exception;

/** Le ticket n'existe pas, ou appartient à un autre compte : les deux cas ont la même réponse. */
public class TicketIntrouvableException extends RuntimeException {

    public TicketIntrouvableException(long ticketId) {
        super("Aucun ticket " + ticketId + " parmi vos tickets");
    }
}
