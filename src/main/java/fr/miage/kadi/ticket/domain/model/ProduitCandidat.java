package fr.miage.kadi.ticket.domain.model;

import java.util.Optional;

/** Produit du catalogue présélectionné pour un libellé ; nom et marque déjà normalisés côté catalogue. */
public record ProduitCandidat(long id, String libelle, String nom, Optional<String> marque, Optional<Format> format) {
}
