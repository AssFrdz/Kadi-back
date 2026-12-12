package fr.miage.kadi.ticket.domain.model;

import fr.miage.kadi.ticket.domain.exception.DonneeTicketInvalideException;
import java.math.BigDecimal;

/**
 * Conditionnement d'un produit, lu dans son libellé : 1,5 L, 750 g, 2 pièces.
 * À ne pas confondre avec la quantité achetée (le « 2 » de « 2 x 1,80 »).
 */
public record Format(BigDecimal valeur, UniteFormat unite) {

    public Format {
        if (valeur == null || unite == null) {
            throw new DonneeTicketInvalideException("Un format a une valeur et une unité");
        }
        if (valeur.signum() <= 0) {
            throw new DonneeTicketInvalideException("Un format est strictement positif : " + valeur);
        }
    }

    /** Vrai si les deux formats désignent le même conditionnement après conversion (1,5 L = 150 cl). */
    public boolean estEquivalentA(Format autre) {
        // TODO(Assia) : convertir dans l'unité de base (g, ml, pièce) puis comparer avec compareTo
        throw new UnsupportedOperationException("À implémenter");
    }
}
