package fr.miage.kadi.ticket.application.port.in;

import fr.miage.kadi.ticket.application.port.out.MagasinTicket;
import fr.miage.kadi.ticket.domain.model.Rapprochement;
import fr.miage.kadi.ticket.domain.model.ResultatCorrection;
import fr.miage.kadi.ticket.domain.model.TicketLu;
import java.util.List;
import java.util.Optional;

/**
 * Ce que l'écran d'import affiche après l'analyse.
 *
 * @param magasin      magasin du ticket, vide s'il n'est pas dans la base
 * @param prixPartages vrai si les prix ont été envoyés aux prix fiables : case cochée et magasin connu
 */
public record ResultatImport(
        long ticketId,
        Optional<MagasinTicket> magasin,
        boolean prixPartages,
        TicketLu ticket,
        ResultatCorrection correction,
        List<Rapprochement> rapprochements) {

    public ResultatImport {
        rapprochements = List.copyOf(rapprochements);
    }
}
