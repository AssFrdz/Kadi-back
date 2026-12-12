package fr.miage.kadi.ticket.domain.model;

import java.util.List;
import java.util.Optional;

/**
 * Résultat de la correction par le total.
 *
 * @param ticket         ticket avec la correction appliquée s'il y en a une, sinon le ticket d'origine
 * @param correction     la correction unique trouvée, vide sinon
 * @param coherent       vrai si la somme des articles égale le total imprimé (après correction éventuelle)
 * @param rangsSuspects  rangs à signaler à l'utilisateur quand aucune correction unique n'a été trouvée
 */
public record ResultatCorrection(
        TicketLu ticket, Optional<Correction> correction, boolean coherent, List<Integer> rangsSuspects) {

    public ResultatCorrection {
        rangsSuspects = List.copyOf(rangsSuspects);
    }
}
