package fr.miage.kadi.comparaison.application.port.in;

import fr.miage.kadi.comparaison.domain.model.Offre;

/**
 * Un magasin dont le prix est dans une autre unité (au kilo, au litre) que celle des prix comparés : il n'entre pas
 * dans le front de Pareto, mais il est rendu pour que l'utilisateur sache pourquoi.
 */
public record OffreDAutreUnite(Offre offre, String unite, String uniteComparee) {
}
