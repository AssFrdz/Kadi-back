package fr.miage.kadi.ticket.application.port.out;

import java.util.List;

/** Un ticket enregistré et ses lignes, dans l'ordre du ticket. */
public record TicketDetail(TicketResume ticket, List<LigneTicketVue> lignes) {

    public TicketDetail {
        lignes = List.copyOf(lignes);
    }
}
