package fr.miage.kadi.ticket.domain.model;

/** États de la machine à états qui lit le ticket de haut en bas. */
public enum Zone {
    /** Nom du magasin, adresse, date : avant le premier article. */
    EN_TETE,
    /** Lignes d'articles, de quantité (« 2 x 1,20 ») et de remise. */
    ARTICLES,
    /** La ligne du total vient d'être lue. */
    TOTAL,
    /** Paiement, TVA, remerciements : lignes ignorées, sauf le numéro de ticket. */
    PIED
}
