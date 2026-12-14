package fr.miage.kadi.ticket.domain.algo;

import fr.miage.kadi.ticket.domain.model.ArticleTicket;
import fr.miage.kadi.ticket.domain.model.EtatRapprochement;
import fr.miage.kadi.ticket.domain.model.LibelleAnalyse;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import fr.miage.kadi.ticket.domain.model.Rapprochement;
import java.util.List;
import java.util.Optional;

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

    public Rapprochement rapprocher(
            ArticleTicket article,
            LibelleAnalyse libelle,
            List<ProduitCandidat> candidats) {

        ProduitCandidat meilleurProduit = null;
        double meilleurScore = 0.0;

        for (ProduitCandidat candidat : candidats) {

            double scoreCourant =
                    score.score(libelle, candidat);

            boolean meilleur =
                    scoreCourant > meilleurScore;

            boolean egalite =
                    Double.compare(scoreCourant, meilleurScore) == 0
                            && meilleurProduit != null
                            && candidat.id() < meilleurProduit.id();

            if (meilleur || egalite) {
                meilleurScore = scoreCourant;
                meilleurProduit = candidat;
            }
        }

        EtatRapprochement etat;

        if (meilleurProduit == null) {
            etat = EtatRapprochement.INCONNUE;
        } else if (meilleurScore >= SEUIL_AUTOMATIQUE) {
            etat = EtatRapprochement.RAPPROCHEE_AUTO;
        } else if (meilleurScore >= SEUIL_VALIDATION) {
            etat = EtatRapprochement.A_VALIDER;
        } else {
            etat = EtatRapprochement.INCONNUE;
            meilleurProduit = null;
        }

        return new Rapprochement(
            article,
            Optional.ofNullable(meilleurProduit),
            meilleurScore,
            etat
        );


    }
}