package fr.miage.kadi.ticket.adapter.in.web;

import fr.miage.kadi.ticket.application.port.in.ResultatImport;
import fr.miage.kadi.ticket.application.port.out.MagasinTicket;
import fr.miage.kadi.ticket.domain.model.ArticleTicket;
import fr.miage.kadi.ticket.domain.model.Correction;
import fr.miage.kadi.ticket.domain.model.Montant;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import fr.miage.kadi.ticket.domain.model.Rapprochement;
import fr.miage.kadi.ticket.domain.model.TicketLu;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Ce que l'écran d'import affiche : les lignes avec leur état et leur score, le total lu et le total calculé,
 * la correction proposée ou les lignes suspectes. Une valeur absente vaut {@code null}.
 *
 * @param magasin      magasin du ticket, {@code null} s'il n'est pas dans la base
 * @param prixPartages vrai si les prix ont été envoyés aux prix fiables (case cochée et magasin connu)
 * @param message      explication à afficher quand le ticket est importé sans magasin
 */
record TicketImporteReponse(
        long id,
        MagasinReponse magasin,
        boolean prixPartages,
        String message,
        String nomMagasinLu,
        LocalDateTime acheteLe,
        String numeroTicket,
        BigDecimal totalImprime,
        BigDecimal totalCalcule,
        boolean coherent,
        CorrectionReponse correction,
        List<Integer> rangsSuspects,
        List<String> lignesNonReconnues,
        List<LigneReponse> lignes) {

    /** Sans magasin, le ticket est gardé, mais ses prix ne peuvent servir à personne. */
    static final String SANS_MAGASIN = "Magasin non reconnu : le ticket est enregistré, mais ses prix ne sont pas "
            + "partagés. Réimportez-le en choisissant le magasin (magasinId) s'il est dans la liste.";

    record MagasinReponse(long id, String nom) {

        static MagasinReponse de(MagasinTicket magasin) {
            return new MagasinReponse(magasin.magasinId(), magasin.nom());
        }
    }

    record CorrectionReponse(int rang, String lu, BigDecimal corrige) {

        static CorrectionReponse de(Correction correction) {
            return new CorrectionReponse(correction.rang(), correction.avant().brut(), correction.apres().valeur());
        }
    }

    record LigneReponse(
            int rang,
            String libelle,
            BigDecimal quantite,
            BigDecimal prixUnitaire,
            BigDecimal remise,
            String montantLu,
            BigDecimal montant,
            Long produitId,
            String produitLibelle,
            double score,
            String etat) {

        static LigneReponse de(Rapprochement rapprochement) {
            ArticleTicket article = rapprochement.article();
            return new LigneReponse(
                    article.rang(),
                    article.libelleBrut(),
                    article.quantite(),
                    article.prixUnitaire().map(Montant::valeur).orElse(null),
                    article.remise().valeur(),
                    article.montant().brut(),
                    article.montant().montant().map(Montant::valeur).orElse(null),
                    rapprochement.produit().map(ProduitCandidat::id).orElse(null),
                    rapprochement.produit().map(ProduitCandidat::libelle).orElse(null),
                    Math.round(rapprochement.score() * 1000) / 1000.0,
                    rapprochement.etat().name());
        }
    }

    static TicketImporteReponse de(ResultatImport resultat) {
        TicketLu ticket = resultat.ticket();
        BigDecimal totalCalcule = ticket.articles().stream()
                .flatMap(article -> article.montant().montant().stream())
                .map(Montant::valeur)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new TicketImporteReponse(
                resultat.ticketId(),
                resultat.magasin().map(MagasinReponse::de).orElse(null),
                resultat.prixPartages(),
                resultat.magasin().isEmpty() ? SANS_MAGASIN : null,
                ticket.nomMagasin().orElse(null),
                ticket.acheteLe().orElse(null),
                ticket.numeroTicket().orElse(null),
                ticket.totalImprime().map(Montant::valeur).orElse(null),
                totalCalcule,
                resultat.correction().coherent(),
                resultat.correction().correction().map(CorrectionReponse::de).orElse(null),
                resultat.correction().rangsSuspects(),
                ticket.lignesNonReconnues(),
                resultat.rapprochements().stream().map(LigneReponse::de).toList());
    }
}
