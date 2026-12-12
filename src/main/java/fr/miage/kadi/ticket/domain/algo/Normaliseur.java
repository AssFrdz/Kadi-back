package fr.miage.kadi.ticket.domain.algo;

import fr.miage.kadi.ticket.domain.model.LibelleAnalyse;
import java.util.Set;

/**
 * Normalisation des libellés (étape 3 de la fiche F4) : minuscules, sans accents, sans ponctuation
 * ni caractères spéciaux, puis extraction de la marque et du format.
 */
public final class Normaliseur {

    /** Par exemple « Coca-Cola Zéro » → « coca cola zero » (à préciser selon tes règles). */
    public String normaliser(String texte) {
        // TODO(Assia) : java.text.Normalizer (forme NFD) puis suppression des diacritiques
        throw new UnsupportedOperationException("À implémenter");
    }

    /**
     * @param libelleBrut     libellé de caisse
     * @param marquesConnues  marques du catalogue et abréviations de l'enseigne, déjà normalisées
     */
    public LibelleAnalyse analyser(String libelleBrut, Set<String> marquesConnues) {
        // TODO(Assia) : motifs du format (15L, 750G, X2, 6X33CL), puis recherche de la marque
        throw new UnsupportedOperationException("À implémenter");
    }
}
