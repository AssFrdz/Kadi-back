package fr.miage.kadi.ticket.application.port.out;

import fr.miage.kadi.ticket.domain.model.EmpreinteTicket;
import java.util.List;
import java.util.Optional;

/** Persistance des tickets et de leurs lignes. */
public interface Tickets {

    boolean existe(long compteId, EmpreinteTicket empreinte);

    /** @return l'identifiant du ticket enregistré */
    long enregistrer(TicketAEnregistrer ticket);

    /** Tickets du compte, du plus récent au plus ancien (date d'achat). */
    List<TicketResume> duCompte(long compteId);

    /** Vide si le ticket n'existe pas ou appartient à un autre compte. */
    Optional<TicketDetail> trouver(long compteId, long ticketId);
}
