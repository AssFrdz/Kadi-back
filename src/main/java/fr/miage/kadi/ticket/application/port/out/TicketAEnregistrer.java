package fr.miage.kadi.ticket.application.port.out;

import fr.miage.kadi.ticket.domain.model.EmpreinteTicket;
import fr.miage.kadi.ticket.domain.model.Montant;
import fr.miage.kadi.ticket.domain.model.Rapprochement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Un ticket analysé, prêt à être enregistré avec ses lignes ; sans magasin s'il n'a pas été trouvé. */
public record TicketAEnregistrer(
        long compteId,
        Optional<MagasinTicket> magasin,
        LocalDateTime acheteLe,
        Montant total,
        EmpreinteTicket empreinte,
        boolean reutiliserPrix,
        boolean reutiliserCatalogue,
        List<Rapprochement> lignes) {

    public TicketAEnregistrer {
        lignes = List.copyOf(lignes);
    }
}
