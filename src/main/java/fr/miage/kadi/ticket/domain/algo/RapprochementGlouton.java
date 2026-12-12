package fr.miage.kadi.ticket.domain.algo;

import fr.miage.kadi.ticket.domain.model.ArticleTicket;
import fr.miage.kadi.ticket.domain.model.LibelleAnalyse;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import fr.miage.kadi.ticket.domain.model.Rapprochement;
import java.util.List;

/**
 * Étape 4 de la fiche F4 : pour un article, garde le candidat de meilleur score (départage par
 * identifiant croissant en cas d'égalité), puis décide selon les seuils.
 * La recherche dans la table des correspondances validées est faite avant, par le service.
 * Complexité visée : O(k × ℓ) par article, pour k candidats et des libellés de longueur ℓ.
 */
public final class RapprochementGlouton {

    public static final double SEUIL_AUTOMATIQUE = 0.90;
    public static final double SEUIL_VALIDATION = 0.70;

    private final ScoreDeRessemblance score;

    public RapprochementGlouton(ScoreDeRessemblance score) {
        this.score = score;
    }

    public Rapprochement rapprocher(ArticleTicket article, LibelleAnalyse libelle, List<ProduitCandidat> candidats) {
        // TODO(Assia) : ton pseudo-code de la fiche, section 4
        throw new UnsupportedOperationException("À implémenter");
    }
}
