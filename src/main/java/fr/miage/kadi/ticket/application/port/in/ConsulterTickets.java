package fr.miage.kadi.ticket.application.port.in;

import fr.miage.kadi.ticket.application.port.out.TicketDetail;
import fr.miage.kadi.ticket.application.port.out.TicketResume;
import java.util.List;
import java.util.Optional;

/** Retrouver ses achats : un utilisateur ne voit que ses propres tickets. */
public interface ConsulterTickets {

    List<TicketResume> mesTickets(long compteId);

    /** Vide si le ticket n'existe pas ou n'appartient pas à ce compte. */
    Optional<TicketDetail> monTicket(long compteId, long ticketId);
}
