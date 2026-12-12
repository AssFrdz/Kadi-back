package fr.miage.kadi.ticket.application.port.in;

import fr.miage.kadi.ticket.domain.model.Rapprochement;
import fr.miage.kadi.ticket.domain.model.ResultatCorrection;
import fr.miage.kadi.ticket.domain.model.TicketLu;
import java.util.List;

/** Ce que l'écran d'import affiche après l'analyse. */
public record ResultatImport(
        long ticketId,
        TicketLu ticket,
        ResultatCorrection correction,
        List<Rapprochement> rapprochements) {

    public ResultatImport {
        rapprochements = List.copyOf(rapprochements);
    }
}
