package fr.miage.kadi.ticket.domain.model;

import fr.miage.kadi.ticket.domain.exception.DonneeTicketInvalideException;
import java.math.BigDecimal;
import java.util.Optional;

/**
 * Un article lu sur le ticket, après rattachement de sa ligne de quantité et de sa remise éventuelles.
 *
 * @param rang         position de la ligne d'article dans le ticket, à partir de 1
 * @param libelleBrut  libellé tel que lu par l'OCR, par exemple « COCA ZERO 15L »
 * @param quantite     quantité achetée : 2 pour « 2 x 1,05 », 0,532 pour un produit pesé
 * @param prixUnitaire prix d'une unité achetée, lu sur la ligne de quantité ; vide s'il n'y en a pas
 *                     (il vaut alors le montant pour une quantité de 1) ou s'il est illisible
 * @param remise       remise rattachée à cet article, {@link Montant#ZERO} sinon
 * @param montant      montant de la ligne tel qu'imprimé, remise déduite, avec son texte d'origine :
 *                     c'est lui que la correction par le total peut corriger
 */
public record ArticleTicket(
        int rang,
        String libelleBrut,
        BigDecimal quantite,
        Optional<Montant> prixUnitaire,
        Montant remise,
        MontantLu montant) {

    public ArticleTicket {
        if (rang < 1) {
            throw new DonneeTicketInvalideException("Le rang commence à 1 : " + rang);
        }
        if (libelleBrut == null || libelleBrut.isBlank()) {
            throw new DonneeTicketInvalideException("Un article a un libellé");
        }
        if (quantite == null || quantite.signum() <= 0) {
            throw new DonneeTicketInvalideException("La quantité est strictement positive : " + quantite);
        }
        if (prixUnitaire == null || remise == null || montant == null) {
            throw new DonneeTicketInvalideException("Prix unitaire (éventuellement vide), remise et montant sont obligatoires");
        }
    }
}
