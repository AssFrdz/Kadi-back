package fr.miage.kadi.ticket.domain.model;

import fr.miage.kadi.ticket.domain.exception.DonneeTicketInvalideException;
import java.util.Optional;

/**
 * Décision prise pour un article : produit retenu, score et état.
 * Invariant : un rapprochement INCONNUE n'a pas de produit, les autres en ont un.
 */
public record Rapprochement(ArticleTicket article, Optional<ProduitCandidat> produit, double score, EtatRapprochement etat) {

    public Rapprochement {
        if (article == null || produit == null || etat == null) {
            throw new DonneeTicketInvalideException("Article, produit (éventuellement vide) et état sont obligatoires");
        }
        if (score < 0 || score > 1) {
            throw new DonneeTicketInvalideException("Un score est entre 0 et 1 : " + score);
        }
        if ((etat == EtatRapprochement.INCONNUE) != produit.isEmpty()) {
            throw new DonneeTicketInvalideException("Seul un rapprochement INCONNUE est sans produit");
        }
    }
}
