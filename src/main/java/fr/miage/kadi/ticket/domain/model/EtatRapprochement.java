package fr.miage.kadi.ticket.domain.model;

/** État d'une ligne de ticket vis-à-vis du catalogue (voir le schéma de la fiche F4). */
public enum EtatRapprochement {
    /** Score ≥ 0,90 ou libellé déjà validé pour l'enseigne. */
    RAPPROCHEE_AUTO,
    /** 0,70 ≤ score < 0,90 : proposée à l'administrateur. */
    A_VALIDER,
    /** Score < 0,70, ou proposition refusée. */
    INCONNUE,
    /** Confirmée par l'administrateur. */
    VALIDEE
}
