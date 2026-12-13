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
    private static BigDecimal convertirEnBase(
        BigDecimal valeur,
        UniteFormat unite) {

    return switch (unite) {

        case KILOGRAMME ->
                valeur.multiply(
                        BigDecimal.valueOf(1000));

        case LITRE ->
                valeur.multiply(
                        BigDecimal.valueOf(1000));

        case CENTILITRE ->
                valeur.multiply(
                        BigDecimal.TEN);

        default ->
                valeur;
    };
}

private static UniteFormat uniteDeBase(
        UniteFormat unite) {

    return switch (unite) {

        case KILOGRAMME -> UniteFormat.GRAMME;
        case MILLILITRE -> UniteFormat.MILLILITRE;
        case CENTILITRE -> UniteFormat.MILLILITRE;
        case LITRE -> UniteFormat.MILLILITRE;

        default -> unite;
    };
}

    /** Vrai si les deux formats désignent le même conditionnement après conversion (1,5 L = 150 cl). */
    public boolean estEquivalentA(
        Format autre) {

    if (autre == null) {
        return false;
    }

    BigDecimal thisValeur = convertirEnBase(
            valeur,
            unite
    );

    BigDecimal autreValeur = convertirEnBase(
            autre.valeur,
            autre.unite
    );

    UniteFormat thisBase =
            uniteDeBase(unite);

    UniteFormat autreBase =
            uniteDeBase(autre.unite);

    return thisBase == autreBase
            && thisValeur.compareTo(autreValeur) == 0;
}
}
