package fr.miage.kadi.ticket.domain.algo;

import fr.miage.kadi.ticket.domain.model.LibelleAnalyse;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;

/**
 * Score entre un libellé analysé et un produit candidat :
 * 0,6 × nom (Dice) + 0,3 × marque (identique ou non) + 0,1 × format (équivalent ou non).
 */
public final class ScoreDeRessemblance {

    static final double POIDS_NOM = 0.6;
    static final double POIDS_MARQUE = 0.3;
    static final double POIDS_FORMAT = 0.1;

    private final SimilariteDice dice;

    public ScoreDeRessemblance(SimilariteDice dice) {
        this.dice = dice;
    }

    public double score(LibelleAnalyse libelle, ProduitCandidat produit) {
        // TODO(Assia) : une marque ou un format absent d'un côté donne 0 pour ce critère
        throw new UnsupportedOperationException("À implémenter");
    }
}
