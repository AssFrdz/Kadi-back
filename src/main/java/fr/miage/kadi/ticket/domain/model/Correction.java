package fr.miage.kadi.ticket.domain.model;

/** Correction d'un prix mal lu, proposée par la correction par le total (« 185 » → « 1,85 »). */
public record Correction(int rang, Montant avant, Montant apres) {
}
