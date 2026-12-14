package fr.miage.kadi.comparaison.domain.model;

import fr.miage.kadi.comparaison.domain.exception.DonneeInvalideException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Ce qu'un magasin propose pour un produit : son prix, sa distance et la confiance de ce prix.
 * Le prix est en centimes et la distance en hectomètres (100 m) : on compare des valeurs déjà arrondies,
 * pour qu'un écart invisible pour l'utilisateur ne suffise pas à écarter un magasin.
 */
public record Offre(long magasinId, String magasin, long prixCentimes, int distanceHectometres, Confiance confiance) {

    public Offre {
        if (magasin == null || magasin.isBlank() || confiance == null) {
            throw new DonneeInvalideException("Une offre désigne son magasin et la confiance de son prix");
        }
        if (prixCentimes <= 0 || distanceHectometres < 0) {
            throw new DonneeInvalideException("Une offre a un prix strictement positif et une distance positive");
        }
    }

    /** Arrondit le prix au centime le plus proche (12,604 € donne 1 260 centimes). */
    public static Offre de(long magasinId, String magasin, BigDecimal prixEuros, int distanceHectometres, Confiance confiance) {
        long centimes = prixEuros.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
        return new Offre(magasinId, magasin, centimes, distanceHectometres, confiance);
    }
}
