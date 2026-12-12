package fr.miage.kadi.ticket.domain.model;

import java.util.Optional;

/**
 * Libellé de caisse après normalisation : « COCA ZERO 15L » → nom « zero », marque « coca », format 1,5 L.
 *
 * @param normalise libellé complet normalisé, clé de la table des correspondances
 * @param nom       ce qui reste une fois la marque et le format retirés
 * @param marque    marque reconnue, vide sinon
 * @param format    format reconnu, vide sinon
 */
public record LibelleAnalyse(String normalise, String nom, Optional<String> marque, Optional<Format> format) {
}
