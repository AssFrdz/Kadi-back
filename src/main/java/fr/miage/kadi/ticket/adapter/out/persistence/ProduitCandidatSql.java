package fr.miage.kadi.ticket.adapter.out.persistence;

import fr.miage.kadi.ticket.domain.algo.Normaliseur;
import fr.miage.kadi.ticket.domain.exception.DonneeTicketInvalideException;
import fr.miage.kadi.ticket.domain.model.Format;
import fr.miage.kadi.ticket.domain.model.LibelleAnalyse;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import java.util.Map;
import java.util.Optional;

/**
 * Construit un {@link ProduitCandidat} à partir d'une ligne de la table produit : le nom, la marque et le format
 * sont normalisés avec le même {@link Normaliseur} que les libellés de caisse, pour que le score compare
 * des textes comparables.
 */
final class ProduitCandidatSql {

    /** Même normalisation que F1 côté SQL : minuscules, sans accent. */
    static final String NORMALISER = """
            lower(translate(%s,
                'ÀÂÄÁÃÅÇÉÈÊËÍÌÎÏÑÓÒÔÖÕÚÙÛÜÝŸàâäáãåçéèêëíìîïñóòôöõúùûüýÿ',
                'AAAAAACEEEEIIIINOOOOOUUUUYYaaaaaaceeeeiiiinooooouuuuyy'))
            """;

    private ProduitCandidatSql() {
    }

    static ProduitCandidat candidat(Normaliseur normaliseur, long id, String libelle, String marque, String format) {
        // le catalogue peut lister plusieurs marques séparées par des virgules : la première est la principale
        Optional<String> marqueNormalisee = Optional.ofNullable(marque)
                .map(texte -> texte.split(",")[0])
                .map(normaliseur::normaliser)
                .filter(texte -> !texte.isBlank());
        Map<String, String> marques = marqueNormalisee
                .map(texte -> Map.of(texte, texte))
                .orElse(Map.of());

        LibelleAnalyse analyse = analyser(normaliseur, libelle, marques)
                .orElseGet(() -> new LibelleAnalyse(normaliseur.normaliser(libelle),
                        normaliseur.normaliser(libelle), Optional.empty(), Optional.empty()));
        Optional<Format> formatProduit = analyse.format()
                .or(() -> Optional.ofNullable(format).flatMap(texte -> analyser(normaliseur, texte, Map.of()))
                        .flatMap(LibelleAnalyse::format));

        return new ProduitCandidat(id, libelle, analyse.nom(), analyse.marque().or(() -> marqueNormalisee), formatProduit);
    }

    /** Un libellé du catalogue peut contenir un format absurde (« 0 g ») : on l'ignore plutôt que d'échouer. */
    private static Optional<LibelleAnalyse> analyser(Normaliseur normaliseur, String texte, Map<String, String> marques) {
        try {
            return Optional.of(normaliseur.analyser(texte, marques));
        } catch (DonneeTicketInvalideException | NumberFormatException erreur) {
            return Optional.empty();
        }
    }
}
