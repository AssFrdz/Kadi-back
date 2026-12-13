package fr.miage.kadi.ticket.domain.model;

/**
 * Correction d'un montant mal lu, proposée par la correction par le total.
 *
 * @param rang  rang de l'article corrigé
 * @param avant montant tel que lu, avec son texte d'origine (« 185 », « 1,8S »)
 * @param apres montant retenu, qui rend la somme des articles égale au total (1,85)
 */
public record Correction(int rang, MontantLu avant, Montant apres) {
}
