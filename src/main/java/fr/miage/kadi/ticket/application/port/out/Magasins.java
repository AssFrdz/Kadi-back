package fr.miage.kadi.ticket.application.port.out;

import java.util.Optional;

/** Retrouve le magasin du ticket : choisi par l'utilisateur, ou reconnu à partir du nom lu dans l'en-tête. */
public interface Magasins {

    Optional<MagasinTicket> trouver(String nomLu);

    Optional<MagasinTicket> parId(long magasinId);
}
