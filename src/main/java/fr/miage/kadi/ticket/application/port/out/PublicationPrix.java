package fr.miage.kadi.ticket.application.port.out;

import fr.miage.kadi.ticket.domain.model.Montant;
import java.time.LocalDateTime;

/**
 * Envoie un prix au module prix (F2), preuve de type TICKET, référence externe « ticket:&lt;id&gt;:&lt;rang&gt; ».
 * Appelé seulement si l'utilisateur a accepté la réutilisation pour les prix fiables.
 */
public interface PublicationPrix {

    void publier(long ticketId, int rang, long produitId, long magasinId, Montant prixUnitaire, LocalDateTime releveLe, long compteId);
}
