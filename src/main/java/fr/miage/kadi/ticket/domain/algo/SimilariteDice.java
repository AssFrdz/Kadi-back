package fr.miage.kadi.ticket.domain.algo;

/**
 * Coefficient de Dice sur les bigrammes de caractères (Dice, 1945) : 2 × |A ∩ B| / (|A| + |B|), entre 0 et 1.
 * Propriétés à vérifier avec jqwik : borné entre 0 et 1, symétrique, 1 pour deux chaînes identiques non vides.
 */
public final class SimilariteDice {

    public double score(String premier, String second) {
        // TODO(Assia)
        throw new UnsupportedOperationException("À implémenter");
    }
}
