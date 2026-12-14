package fr.miage.kadi.ticket.domain.algo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import fr.miage.kadi.ticket.domain.model.ArticleTicket;
import fr.miage.kadi.ticket.domain.model.Correction;
import fr.miage.kadi.ticket.domain.model.Montant;
import fr.miage.kadi.ticket.domain.model.MontantLu;
import fr.miage.kadi.ticket.domain.model.ResultatCorrection;
import fr.miage.kadi.ticket.domain.model.TicketLu;

/**
 * Étape 2 de la fiche F4 : correction par le total.
 *
 * <p>Si la somme des montants des articles diffère du total imprimé, ou si un montant est illisible,
 * on génère pour chaque article, une ligne à la fois, des variantes du <strong>texte brut</strong>
 * du montant ({@link fr.miage.kadi.ticket.domain.model.MontantLu#brut()}) : virgule perdue
 * (« 185 » → « 1,85 »), confusions O/0, S/5, B/8, I/1 (« 1,8S » → « 1,85 »).
 * On ne retient une correction que si elle est unique et rend la somme égale au total.
 * Complexité visée : O(L × c), c étant le nombre fixe de variantes essayées par ligne.
 */


public final class CorrecteurParTotal {

    public ResultatCorrection corriger(TicketLu ticket) {

        if (ticket.totalImprime().isEmpty()) {
            return new ResultatCorrection(
                    ticket,
                    Optional.empty(),
                    false,
                    List.of()
            );
        }

        BigDecimal totalImprime =
                ticket.totalImprime()
                        .get()
                        .valeur();

        BigDecimal sommeArticles =
                ticket.articles()
                        .stream()
                        .map(ArticleTicket::montant)
                        .map(MontantLu::montant)
                        .flatMap(Optional::stream)
                        .map(Montant::valeur)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (sommeArticles.compareTo(totalImprime) == 0) {
            return new ResultatCorrection(
                    ticket,
                    Optional.empty(),
                    true,
                    List.of()
            );
        }

        List<Integer> rangsSuspects = new ArrayList<>();

        Correction correctionTrouvee = null;
        int nombreCorrectionsValides = 0;

        for (ArticleTicket article : ticket.articles()) {

            Optional<Montant> montantOriginalOption =
                    article.montant().montant();

            BigDecimal montantOriginal =
                    montantOriginalOption
                            .map(Montant::valeur)
                            .orElse(BigDecimal.ZERO);

            for (BigDecimal candidat :
                    genererCorrections(article.montant().brut())) {

                BigDecimal nouvelleSomme =
                        sommeArticles
                                .subtract(montantOriginal)
                                .add(candidat);

                if (nouvelleSomme.compareTo(totalImprime) == 0) {

                    nombreCorrectionsValides++;

                    correctionTrouvee =
                            new Correction(
                                    article.rang(),
                                    article.montant(),
                                    new Montant(candidat)
                            );

                    rangsSuspects.add(article.rang());
                }
            }
        }

        if (nombreCorrectionsValides == 1 && correctionTrouvee != null) {

            List<ArticleTicket> articlesCorriges = new ArrayList<>();

        for (ArticleTicket article : ticket.articles()) {

        if (article.rang() == correctionTrouvee.rang()) {

                articlesCorriges.add(
                        new ArticleTicket(
                                article.rang(),
                                article.libelleBrut(),
                                article.quantite(),
                                article.prixUnitaire(),
                                article.remise(),
                                MontantLu.lisible(
                                        correctionTrouvee.apres()
                                                        .valeur()
                                                        .toPlainString(),
                                        correctionTrouvee.apres()
                                )
                        )
                );

        } else {

                articlesCorriges.add(article);
        }
        }

        TicketLu ticketCorrige =
                new TicketLu(
                        ticket.nomMagasin(),
                        ticket.acheteLe(),
                        ticket.numeroTicket(),
                        articlesCorriges,
                        ticket.totalImprime(),
                        ticket.lignesNonReconnues()
                );

                return new ResultatCorrection(
                        ticketCorrige,
                        Optional.of(correctionTrouvee),
                        true,
                        List.of()
                );
        }

        return new ResultatCorrection(
                ticket,
                Optional.empty(),
                false,
                rangsSuspects
        );
    }

    private List<BigDecimal> genererCorrections(String brut) {

        List<BigDecimal> corrections = new ArrayList<>();

        if (brut == null || brut.isBlank()) {
            return corrections;
        }

        String corrige = brut
                .replace('O', '0')
                .replace('o', '0')
                .replace('S', '5')
                .replace('s', '5')
                .replace('B', '8')
                .replace('I', '1')
                .replace('l', '1');

        ajouterSiValide(corrections, corrige);

        if (!corrige.contains(",")
                && !corrige.contains(".")
                && corrige.length() >= 3) {

            String avecVirgule =
                    corrige.substring(0, corrige.length() - 2)
                            + ","
                            + corrige.substring(corrige.length() - 2);

            ajouterSiValide(corrections, avecVirgule);
        }

        return corrections;
    }

    private void ajouterSiValide(
            List<BigDecimal> corrections,
            String texte) {

        try {
            String normalise =
                    texte.replace(',', '.');

            corrections.add(
                    new BigDecimal(normalise)
            );

        } catch (NumberFormatException ignore) {
            // Variante ignorée
        }
    }
}