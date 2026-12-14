package fr.miage.kadi.ticket.application.port.in;

import fr.miage.kadi.ticket.domain.model.Montant;
import java.util.Optional;

/** L'utilisateur corrige le prix ou le produit d'une ligne de son ticket. */
public interface CorrigerLigne {

    /** Met aussi à jour le relevé de prix si l'utilisateur avait accepté la réutilisation pour les prix fiables. */
    void corriger(long compteId, long ticketId, int rang, Optional<Montant> nouveauMontant, Optional<Long> nouveauProduitId);
}
