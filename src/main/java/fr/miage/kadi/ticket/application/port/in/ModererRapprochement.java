package fr.miage.kadi.ticket.application.port.in;

/** Décisions de l'administrateur sur les lignes A_VALIDER et INCONNUE. */
public interface ModererRapprochement {

    /** Valide la proposition et mémorise la correspondance pour l'enseigne. */
    void valider(long administrateurId, long ligneId);

    /** Refuse la proposition : la ligne redevient INCONNUE. */
    void refuser(long administrateurId, long ligneId);

    /** Associe la ligne à un produit existant et mémorise la correspondance pour l'enseigne. */
    void associer(long administrateurId, long ligneId, long produitId);
}
