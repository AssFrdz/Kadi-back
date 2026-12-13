package fr.miage.kadi.ticket.application.port.out;

import java.util.Optional;

/**
 * Articles inconnus proposés à l'administrateur (source TICKET, état A_COMPLETER).
 * Appelé seulement si l'utilisateur a accepté la réutilisation dans le catalogue.
 * L'enseigne est vide quand le magasin du ticket n'a pas été trouvé.
 */
public interface PropositionsProduit {

    void proposer(long ticketId, int rang, String libelleBrut, Optional<Long> enseigneId);
}
