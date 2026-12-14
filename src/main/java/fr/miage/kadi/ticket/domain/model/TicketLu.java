package fr.miage.kadi.ticket.domain.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Résultat de la machine à états : ce que l'on a compris du texte du ticket.
 *
 * @param nomMagasin          nom lu dans l'en-tête, vide s'il n'a pas été trouvé
 * @param acheteLe            date et heure d'achat, vides si elles n'ont pas été trouvées
 * @param numeroTicket        numéro lu dans le pied, vide s'il n'existe pas
 * @param articles            articles dans l'ordre du ticket
 * @param totalImprime        total imprimé, vide si la ligne TOTAL n'a pas été lue
 * @param lignesNonReconnues  lignes de la zone ARTICLES qui ne correspondent à aucun motif, gardées pour l'utilisateur
 */
public record TicketLu(
        Optional<String> nomMagasin,
        Optional<LocalDateTime> acheteLe,
        Optional<String> numeroTicket,
        List<ArticleTicket> articles,
        Optional<Montant> totalImprime,
        List<String> lignesNonReconnues) {

    public TicketLu {
        articles = List.copyOf(articles);
        lignesNonReconnues = List.copyOf(lignesNonReconnues);
    }
}
