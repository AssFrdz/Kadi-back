package fr.miage.kadi.ticket.application.port.out;

import java.util.Optional;

/** Retrouve le magasin à partir du nom lu dans l'en-tête. */
public interface Magasins {

    Optional<MagasinTicket> trouver(String nomLu);
}
