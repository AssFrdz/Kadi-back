package fr.miage.kadi.comparaison.application.port.out;

import fr.miage.kadi.comparaison.domain.model.Confiance;
import java.math.BigDecimal;
import java.util.Optional;

/** Le prix fiable d'un produit dans un magasin et sa confiance, calculés par F2 · Prix fiable. */
public interface PrixDesMagasins {

    /** @return vide si F2 n'a aucun relevé exploitable pour ce magasin, ni pour son enseigne */
    Optional<PrixConnu> prix(long produitId, long magasinId);

    /** L'unité (pièce, kilo, litre) évite de comparer un prix à la pièce avec un prix au kilo. */
    record PrixConnu(BigDecimal prixEuros, String unite, Confiance confiance) {
    }
}
