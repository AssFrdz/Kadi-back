package fr.miage.kadi.ticket.domain.algo;
import java.util.HashSet;
import java.util.Set;
/**
 * Coefficient de Dice sur les bigrammes de caractères (Dice, 1945) : 2 × |A ∩ B| / (|A| + |B|), entre 0 et 1.
 * Propriétés à vérifier avec jqwik : borné entre 0 et 1, symétrique, 1 pour deux chaînes identiques non vides.
 */
public final class SimilariteDice {

    public double score(String premier, String second) {

        if (premier == null || second == null) {
            return 0.0;
        }

        if (premier.isEmpty() || second.isEmpty()) {
            return 0.0;
        }

        if (premier.equals(second)) {
            return 1.0;
        }

        Set<String> bigrammesPremier = bigrammes(premier);
        Set<String> bigrammesSecond = bigrammes(second);

        if (bigrammesPremier.isEmpty() || bigrammesSecond.isEmpty()) {
            return 0.0;
        }

        long intersection = bigrammesPremier.stream()
                .filter(bigrammesSecond::contains)
                .count();

        return (2.0 * intersection)
                / (bigrammesPremier.size() + bigrammesSecond.size());
    }

    private Set<String> bigrammes(String texte) {

        Set<String> resultat = new HashSet<>();

        if (texte.length() < 2) {
            return resultat;
        }

        for (int i = 0; i < texte.length() - 1; i++) {
            resultat.add(
                    texte.substring(i, i + 2)
            );
        }

        return resultat;
    }
}