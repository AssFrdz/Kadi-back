package fr.miage.kadi.ticket.application.port.in;

import java.util.List;

/**
 * Garder les articles qu'on n'a pas reconnus sur un ticket : l'utilisateur choisit de les enregistrer comme
 * besoins personnalisés (F1). Ils sont utilisables tout de suite par leur auteur, sans prétendre que le catalogue
 * les a reconnus, et passent en modération chez l'administrateur.
 */
public interface ConserverArticlesInconnus {

    /**
     * @param rangs lignes du ticket à conserver ; chacune doit être une ligne {@code INCONNUE} du ticket
     * @return un besoin par ligne, dans l'ordre des rangs demandés
     * @throws fr.miage.kadi.ticket.application.exception.TicketIntrouvableException si le ticket n'existe pas
     *         ou appartient à un autre compte
     * @throws fr.miage.kadi.ticket.application.exception.LigneNonConservableException si un rang n'est pas
     *         une ligne inconnue de ce ticket
     */
    List<BesoinConserve> conserver(long compteId, long ticketId, List<Integer> rangs);

    /** Besoin personnalisé créé (ou retrouvé, s'il existait déjà avec le même libellé) pour une ligne. */
    record BesoinConserve(int rang, long besoinId, String libelle) {
    }
}
