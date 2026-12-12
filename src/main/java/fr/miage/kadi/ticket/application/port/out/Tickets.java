package fr.miage.kadi.ticket.application.port.out;

import fr.miage.kadi.ticket.domain.model.EmpreinteTicket;

/** Persistance des tickets et de leurs lignes. */
public interface Tickets {

    boolean existe(long compteId, EmpreinteTicket empreinte);

    /** @return l'identifiant du ticket enregistré */
    long enregistrer(TicketAEnregistrer ticket);
}
