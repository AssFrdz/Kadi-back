package fr.miage.kadi.ticket.application.port.out;

/**
 * Articles inconnus proposés à l'administrateur (source TICKET, état A_COMPLETER).
 * Appelé seulement si l'utilisateur a accepté la réutilisation dans le catalogue.
 */
public interface PropositionsProduit {

    void proposer(long ticketId, int rang, String libelleBrut, long enseigneId);
}
