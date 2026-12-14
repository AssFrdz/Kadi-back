package fr.miage.kadi.ticket.application.service;

import fr.miage.kadi.ticket.application.port.in.ConsulterTickets;
import fr.miage.kadi.ticket.application.port.out.TicketDetail;
import fr.miage.kadi.ticket.application.port.out.TicketResume;
import fr.miage.kadi.ticket.application.port.out.Tickets;
import java.util.List;
import java.util.Optional;

/** Lecture des tickets d'un utilisateur. Sans Spring : branché dans {@code ticket.config}. */
public class ConsulterTicketsService implements ConsulterTickets {

    private final Tickets tickets;

    public ConsulterTicketsService(Tickets tickets) {
        this.tickets = tickets;
    }

    @Override
    public List<TicketResume> mesTickets(long compteId) {
        return tickets.duCompte(compteId);
    }

    @Override
    public Optional<TicketDetail> monTicket(long compteId, long ticketId) {
        return tickets.trouver(compteId, ticketId);
    }
}
