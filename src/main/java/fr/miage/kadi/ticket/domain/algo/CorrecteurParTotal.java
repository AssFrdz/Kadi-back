package fr.miage.kadi.ticket.domain.algo;

import fr.miage.kadi.ticket.domain.model.ResultatCorrection;
import fr.miage.kadi.ticket.domain.model.TicketLu;

/**
 * Étape 2 de la fiche F4 : correction par le total.
 *
 * <p>Si la somme des montants des articles diffère du total imprimé, on essaie sur chaque article,
 * une ligne à la fois, les confusions OCR courantes (virgule perdue, O/0, S/5, B/8, I/1).
 * On ne retient une correction que si elle est unique et rend la somme égale au total.
 * Complexité visée : O(L × c), c étant le nombre fixe de corrections essayées par ligne.
 */
public final class CorrecteurParTotal {

    public ResultatCorrection corriger(TicketLu ticket) {
        // TODO(Assia)
        throw new UnsupportedOperationException("À implémenter");
    }
}
