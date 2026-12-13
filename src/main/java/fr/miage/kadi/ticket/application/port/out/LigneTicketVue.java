package fr.miage.kadi.ticket.application.port.out;

import java.math.BigDecimal;

/**
 * Une ligne d'un ticket enregistré, avec son rapprochement. Modèle de lecture : une valeur absente vaut {@code null}.
 *
 * @param montantLu texte lu sur le ticket (« 185 »)
 * @param montant   montant retenu, {@code null} s'il n'a pas pu être lu
 * @param produitId {@code null} pour une ligne INCONNUE
 */
public record LigneTicketVue(
        int rang,
        String libelle,
        BigDecimal quantite,
        BigDecimal prixUnitaire,
        BigDecimal remise,
        String montantLu,
        BigDecimal montant,
        Long produitId,
        String produitLibelle,
        BigDecimal score,
        String etat) {
}
