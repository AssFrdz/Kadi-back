package fr.miage.kadi.ticket.domain.algo;

import fr.miage.kadi.ticket.domain.model.LibelleAnalyse;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;

/**
 * Score entre un libellé analysé et un produit candidat :
 * 0,6 × nom (Dice) + 0,3 × marque (identique ou non) + 0,1 × format (équivalent ou non).
 * <p>
 * Un critère que le ticket n'imprime pas (pas de marque, pas de format) n'est pas compté : le score est ramené
 * sur la somme des poids des critères présents. Sans cela, un libellé sans marque, le cas le plus courant, ne
 * pouvait pas dépasser 0,7 et restait presque toujours sous le seuil de validation.
 * Un critère présent sur le ticket mais absent du produit compte pour 0.
 */

public final class ScoreDeRessemblance {

    static final double POIDS_NOM = 0.6;
    static final double POIDS_MARQUE = 0.3;
    static final double POIDS_FORMAT = 0.1;

    private final SimilariteDice dice;

    public ScoreDeRessemblance(SimilariteDice dice) {
        this.dice = dice;
    }

    public double score(
            LibelleAnalyse libelle,
            ProduitCandidat produit) {

        double scoreNom =
                dice.score(
                        libelle.nom(),
                        produit.nom());

        double scoreMarque =
                comparerMarque(
                        libelle,
                        produit);

        double scoreFormat =
                comparerFormat(
                        libelle,
                        produit);

        double poidsMarque = libelle.marque().isPresent() ? POIDS_MARQUE : 0.0;
        double poidsFormat = libelle.format().isPresent() ? POIDS_FORMAT : 0.0;

        return (POIDS_NOM * scoreNom
                + poidsMarque * scoreMarque
                + poidsFormat * scoreFormat)
                / (POIDS_NOM + poidsMarque + poidsFormat);
    }

    private double comparerMarque(
            LibelleAnalyse libelle,
            ProduitCandidat produit) {

        if (libelle.marque().isEmpty()
                || produit.marque().isEmpty()) {
            return 0.0;
        }

        return libelle.marque()
                .get()
                .equals(produit.marque().get())
                ? 1.0
                : 0.0;
    }

    private double comparerFormat(
            LibelleAnalyse libelle,
            ProduitCandidat produit) {

        if (libelle.format().isEmpty()
                || produit.format().isEmpty()) {
            return 0.0;
        }

        return libelle.format()
                .get()
                .estEquivalentA(
                        produit.format().get())
                ? 1.0
                : 0.0;
    }
}